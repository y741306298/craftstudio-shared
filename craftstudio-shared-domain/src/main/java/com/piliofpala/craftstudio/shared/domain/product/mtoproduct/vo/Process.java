package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo;


import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.file.vo.File;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params.FileAssetParam;

import java.util.ArrayList;
import java.util.List;

public class Process {
    public static class ProcessMetaSnapshot {
        private String name;
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
    private String processMetaId;
    private ProcessMetaSnapshot processMetaSnapshot;
    private Process next;
    private List<ProcessParamConfig> paramConfigs;

    public String getProcessMetaId() {
        return processMetaId;
    }

    public ProcessMetaSnapshot getProcessMetaSnapshot() {
        return processMetaSnapshot;
    }

    public void setProcessMetaSnapshot(ProcessMetaSnapshot processMetaSnapshot) {
        this.processMetaSnapshot = processMetaSnapshot;
    }

    public void setProcessMetaId(String processMetaId) {
        this.processMetaId = processMetaId;
    }

    public Process getNext() {
        return next;
    }

    public void setNext(Process next) {
        this.next = next;
    }

    public List<ProcessParamConfig> getParamConfigs() {
        return paramConfigs;
    }

    public void setParamConfigs(List<ProcessParamConfig> paramConfigs) {
        this.paramConfigs = paramConfigs;
    }

    public List<File> fetchFiles(){
        List<File> files = new ArrayList<>();
        if(paramConfigs == null || paramConfigs.isEmpty()){
            return files;
        }
        paramConfigs.forEach(paramConfig->{
            if(paramConfig.getParam() instanceof FileAssetParam fileAssetParam){
                files.add(fileAssetParam.getFile());
            }
        });
        return files;
    }

    /**
     * 替换【文件资源型参数】的文件
     * @param index
     * @param file
     */
    public void replaceFileAssetParamFile(int index, File file) {
        FileAssetParam fileAssetParam = fetchFileAssetParam(index);
        fileAssetParam.setFile(file);
    }

    public File fetchFileAssetParamFile(int index) {
        return fetchFileAssetParam(index).getFile();
    }

    public FileAssetParam fetchFileAssetParam(int index) {
        if(index<0){
            throw BusinessNotAllowException.badParamsException("index 不能小于0");
        }
        if(paramConfigs == null || paramConfigs.isEmpty()){
            throw BusinessNotAllowException.badParamsException("此工艺无工艺参数！");
        }
        if(index > paramConfigs.size()-1){
            throw BusinessNotAllowException.badParamsException(
                    "只有【"+paramConfigs.size()+"】个工艺参数， 但试图获取第【"+index+"】个工艺的文件，越界了"
            );
        }
        var paramConfig = paramConfigs.get(index);
        if(paramConfig.getParam() instanceof FileAssetParam fileAssetParam){
            return fileAssetParam;
        }else {
            throw BusinessNotAllowException.badParamsException(
                    "第【"+paramConfigs.size()+"】个工艺参数不是文件资源型参数！"
            );
        }
    }
}
