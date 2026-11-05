package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.entity;

import com.piliofpala.craftstudio.shared.domain.file.vo.File;
import com.piliofpala.craftstudio.shared.domain.file.vo.FilePreview;
import com.piliofpala.craftstudio.shared.domain.graphics.vo.Size3D;
import com.piliofpala.craftstudio.shared.domain.product.base.entity.ProductSpec;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.MaterialConfig;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.Process;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.ProcessFlow;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.ProcessParamConfig;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params.AccessoryParam;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params.FileAssetParam;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params.PaddingParam;
import com.piliofpala.craftstudio.shared.domain.product.processmeta.ProcessParamMetaPresetType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MTOProductSpec extends ProductSpec<String> {
    private MaterialConfig materialConfig;
    private ProcessFlow processFlow;

    public MaterialConfig getMaterialConfig() {
        return materialConfig;
    }

    public void setMaterialConfig(MaterialConfig materialConfig) {
        this.materialConfig = materialConfig;
    }

    public ProcessFlow getProcessFlow() {
        return processFlow;
    }

    public void setProcessFlow(ProcessFlow processFlow) {
        this.processFlow = processFlow;
    }

    @Override
    public String getCover() {
        FilePreview previewFile = findRepresentFilePreview();
        if(previewFile!=null){
            return previewFile.getPreview();
        }
        return super.getCover();
    }

    /**
     * 获取代表图片，从根工艺开始依次找寻需要图片的工艺参数，一旦找到即认为是当前MTO产品规格的代表图片。
     */
    public FilePreview findRepresentFilePreview() {
        var processes = processFlow.fetchOrderedProcessList();
        for(Process process : processes){
            var processParamConfigs = process.getParamConfigs();
            if(processParamConfigs == null || processParamConfigs.isEmpty()) {
                continue;
            }
            for(ProcessParamConfig processParamConfig : processParamConfigs) {
                var processParam = processParamConfig.getParam();
                if(processParam instanceof FileAssetParam && ((FileAssetParam) processParam).getFile()!=null){
                    return ((FileAssetParam) processParam).getFile().getFilePreview();
                }
            }
        }
        return null;
    }

    /**
     * 获取所包含的所有配件ids，注意结果不去重，反映的工艺流中配件的原貌，因为不排除有两个或者多个工艺使用同样的配件
     * @return
     */
    public List<String> findIncludesAccessoryIdList() {
        List<Process> processes = processFlow.fetchOrderedProcessList();
        List<String> accessoryIds = new ArrayList<>();
        for(Process process:processes) {
            if(process.getParamConfigs()==null){
                continue;
            }
            var processParams = process.getParamConfigs().stream().map(ProcessParamConfig::getParam).toList();
            for(var processParam: processParams){
                if(processParam instanceof AccessoryParam accessoryParam){
                    accessoryIds.add(accessoryParam.getAccessoryId());
                }
            }
        }
        return accessoryIds;
    }

    /**
     * 获取所包含的所有配件ids, 注意结果是去重的，反映的是工艺流涉及的配件种类
     * @return
     */
    public Set<String> findIncludesAccessoryIdSet() {
        return new HashSet<>(findIncludesAccessoryIdList());
    }

    /**
     * 获取留白参数, 数据上支持多个留白参数，但业务上来看不可能出现多个留白参数
     * @return
     */
    public PaddingParam findPaddingParam() {
        List<Process> processes = processFlow.fetchOrderedProcessList();
        for(Process process:processes) {
            if(process.getParamConfigs()==null){
                continue;
            }
            var processParams = process.getParamConfigs().stream().map(ProcessParamConfig::getParam).toList();
            for(var processParam: processParams){
                if(processParam instanceof PaddingParam paddingParam){
                    return paddingParam;//因此只要取到一个留白参数就直接返回
                }
            }
        }
        return null;
    }

    /**
     * 获取材料尺寸
     * @return
     */
    public Size3D getMaterialSize() {
        if(materialConfig.getMaterialType() == MaterialConfig.MaterialType.WIDE) {
            var size3D = materialConfig.getUsageSize3D();
            PaddingParam paddingParam = findPaddingParam();
            if(paddingParam == null){
                return size3D;
            }
            size3D.setWidth(paddingParam.getLeft() + paddingParam.getRight());
            size3D.setHeight(paddingParam.getTop() + paddingParam.getBottom());
            return size3D;
        }else {
            return materialConfig.getUsageSize3D();
        }
    }

    /**
     * 获取processFlow下第一个节点的paramConfigs
     * @return 第一个工艺的paramConfigs，如果不存在则返回null
     */
    public List<ProcessParamConfig> getFirstProcessParamConfigs() {
        if (processFlow == null) {
            return null;
        }
        List<Process> processes = processFlow.fetchOrderedProcessList();
        if (processes == null || processes.isEmpty()) {
            return null;
        }
        Process firstProcess = processes.get(0);
        return firstProcess.getParamConfigs();
    }

    /**
     * 获取包含presetType为CONTOUR_SLICE_IMG的工艺参数配置的第一个工艺节点
     * @return 包含异形切割图参数的工艺，如果不存在则返回null
     */
    public Process findProcessWithContourSliceImg() {
        if (processFlow == null) {
            return null;
        }
        List<Process> processes = processFlow.fetchOrderedProcessList();
        if (processes == null || processes.isEmpty()) {
            return null;
        }
        
        for (Process process : processes) {
            List<ProcessParamConfig> paramConfigs = process.getParamConfigs();
            if (paramConfigs == null || paramConfigs.isEmpty()) {
                continue;
            }
            
            for (ProcessParamConfig paramConfig : paramConfigs) {
                if (paramConfig.getParam() != null && 
                    paramConfig.getParam().getProcessParamMetaSnapshot() != null) {
                    var snapshot = paramConfig.getParam().getProcessParamMetaSnapshot();
                    if (snapshot.isPresetType(ProcessParamMetaPresetType.CONTOUR_SLICE_IMG)) {
                        return process;
                    }
                }
            }
        }
        return null;
    }
    
    /**
     * 根据工艺参数元数据快照的name查询对应的第一个工艺节点
     * @param name 工艺参数元数据快照的name
     * @return 包含指定name的工艺参数配置的工艺节点，如果不存在则返回null
     */
    public Process findProcessByParamMetaName(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        if (processFlow == null) {
            return null;
        }
        List<Process> processes = processFlow.fetchOrderedProcessList();
        if (processes == null || processes.isEmpty()) {
            return null;
        }
        
        for (Process process : processes) {
            List<ProcessParamConfig> paramConfigs = process.getParamConfigs();
            if (paramConfigs == null || paramConfigs.isEmpty()) {
                continue;
            }
            
            for (ProcessParamConfig paramConfig : paramConfigs) {
                if (paramConfig.getParam() != null && 
                    paramConfig.getParam().getProcessParamMetaSnapshot() != null) {
                    var snapshot = paramConfig.getParam().getProcessParamMetaSnapshot();
                    if (name.equals(snapshot.getName())) {
                        return process;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 获取包含的全部文件
     * @return
     */
    public List<File> fetchFiles() {
        return processFlow.fetchFiles();
    }
}
