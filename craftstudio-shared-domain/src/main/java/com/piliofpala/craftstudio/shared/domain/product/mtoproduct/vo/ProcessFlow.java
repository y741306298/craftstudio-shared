package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo;


import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.file.vo.File;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params.FileAssetParam;

import java.util.ArrayList;
import java.util.List;

public class ProcessFlow {
    private Process rootProcess;
    public List<String> obtainPlainProcessMetaIds() {
        return fetchOrderedProcessList().stream().map(Process::getProcessMetaId).toList();
    }

    public Process getRootProcess() {
        return rootProcess;
    }

    public void setRootProcess(Process rootProcess) {
        this.rootProcess = rootProcess;
    }

    /**
     * 获取工艺有序列表（从根工序到尾工序，按照顺序排列）
     * @return
     */
    public List<Process> fetchOrderedProcessList() {
        List<Process> processes = new ArrayList<>();
        var process = rootProcess;
        while (process != null){
            processes.add(process);
            process = process.getNext();
        }
        return processes;
    }

    public List<File> fetchFiles() {
        List<Process> processes = fetchOrderedProcessList();
        List<File> files = new ArrayList<>();
        if(processes == null || processes.isEmpty()){
            return files;
        }
        processes.forEach(process->{
            files.addAll(process.fetchFiles());
        });
        return files;
    }

    /**
     * 替换某个工艺的某个【文件资源参数类型工艺参数】的文件
     * @param processIndex 工艺索引位置
     * @param paramIndex 工艺参数索引位置
     * @param file 文件
     */
    public void replaceProcessFileAssetParamFile(int processIndex, int paramIndex, File file) {
        List<Process> processes = fetchOrderedProcessList();
        if(processes.isEmpty()) {
            throw BusinessNotAllowException.badParamsException("此工艺流无工艺！");
        }
        if(processIndex > processes.size()-1 || processIndex < 0){
            throw BusinessNotAllowException.badParamsException("processIndex必须在： 0-"+ (processes.size()-1) +" 之间！");
        }
        Process process = processes.get(processIndex);
        process.replaceFileAssetParamFile(paramIndex, file);
    }

    /**
     * 获取某个工艺的某个【文件资源参数类型工艺参数】的文件
     * @param processIndex 工艺索引位置
     * @param paramIndex 工艺参数索引位置
     */
    public File fetchProcessFileAssetParamFile(int processIndex, int paramIndex) {
        List<Process> processes = fetchOrderedProcessList();
        if(processes.isEmpty()) {
            throw BusinessNotAllowException.badParamsException("此工艺流无工艺！");
        }
        if(processIndex > processes.size()-1 || processIndex < 0){
            throw BusinessNotAllowException.badParamsException("processIndex必须在： 0-"+ (processes.size()-1) +" 之间！");
        }
        Process process = processes.get(processIndex);
        return process.fetchFileAssetParamFile(paramIndex);
    }

}
