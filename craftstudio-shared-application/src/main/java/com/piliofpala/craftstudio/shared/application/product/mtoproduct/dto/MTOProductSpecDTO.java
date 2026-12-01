package com.piliofpala.craftstudio.shared.application.product.mtoproduct.dto;


import com.alibaba.fastjson2.JSONObject;
import com.piliofpala.craftstudio.shared.application.file.dto.FileDTO;
import com.piliofpala.craftstudio.shared.application.product.dto.ProductSpecDTO;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.graphics.vo.Point2D;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.entity.MTOProductSpec;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.MaterialConfig;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.Process;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.ProcessFlow;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.ProcessParamConfig;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params.*;
import com.piliofpala.craftstudio.shared.domain.product.processmeta.ProcessParamMetaPresetType;
import com.piliofpala.craftstudio.shared.domain.product.processmeta.ProcessParamMetaType;
import java.util.*;

public class MTOProductSpecDTO {
    /**
     * 用Map结构兼容多态的工艺参数数据
     */
    public static class ProcessParamDTO extends HashMap<String, Object> {
        public ProcessParam toDO() {
            var typeValue = castOrNull(get("type"), String.class);
            if(typeValue == null){
                throw BusinessNotAllowException.badParamsException("无效的 type: "+get("type"));
            }
            ProcessParamMetaType type = null;
            try {
                type = ProcessParamMetaType.valueOf(typeValue);
            } catch (IllegalArgumentException | NullPointerException e) {
                throw BusinessNotAllowException.badParamsException("无效的 type: " + typeValue);
            }
            ProcessParam param = null;
            if(ProcessParamMetaType.ACC == type){
                param = new AccessoryParam(
                        (String) get("accessoryId"),
                        new AccessoryParam.AccessorySnapshot((String) ((Map)get("accessorySnapshot")).get("name"))
                );

                AccessoryParam.AccessorySnapshot accessorySnapshot = new AccessoryParam.AccessorySnapshot();
            } else if(ProcessParamMetaType.HOLE == type){
                var points = get("points");
                if(!(points instanceof List<?>)){
                    throw BusinessNotAllowException.badParamsException("无效的 points: "+points);
                }
                param = new HoleParam(((List<Map<String, Number>>)points).stream()
                        .map(point->new Point2D(point.get("x").floatValue(), point.get("y").floatValue())).toList());
            }else if(ProcessParamMetaType.SLICE == type){
                var xs = get("xs");
                var ys = get("ys");
                if(!(xs instanceof List<?>) || !(ys instanceof List<?>)){
                    throw BusinessNotAllowException.badParamsException(String.format("无效的 xs:%s 或 ys:%s ",xs.toString(), ys.toString()));
                }
                param = new SliceParam(
                        ((List<Number>)xs).stream().map(Number::floatValue).toList(),
                        ((List<Number>)ys).stream().map(Number::floatValue).toList()
                );
            }else if(ProcessParamMetaType.ASSET == type){
                var fileData = get("file");
                if(!(fileData instanceof Map<?,?>)){
                    throw BusinessNotAllowException.badParamsException("无效的 file: "+fileData);
                }
                FileDTO fileDTO = JSONObject.from(fileData).toJavaObject(FileDTO.class);
                param = new FileAssetParam(fileDTO.toDO());

            }else if(ProcessParamMetaType.PADDING == type) {
                var left = get("left");
                var top = get("top");
                var right = get("right");
                var bottom = get("bottom");
                if(!(left instanceof Number) || !(top instanceof Number) || !(right instanceof Number) || !(bottom instanceof Number)){
                    throw BusinessNotAllowException.badParamsException(String.format(
                            "无效的留白参数:%s %s %s %s ",left, top, right, bottom
                    ));
                }
                param = new PaddingParam(
                        ((Number)left).floatValue(),
                        ((Number)top).floatValue(),
                        ((Number)right).floatValue(),
                        ((Number)bottom).floatValue()
                );
            }else if(ProcessParamMetaType.RECT_EDGE_SELECTION == type) {
                var edgesValue = get("edges");
                if(edgesValue instanceof Collection<?> edges) {
                    Set<RectEdgeSelectionParam.RectEdge> edgeSet = new HashSet<>();
                    edges.forEach(edge->edgeSet.add(RectEdgeSelectionParam.RectEdge.valueOf(edge.toString())));
                    param = new RectEdgeSelectionParam(edgeSet);
                }else {
                    throw BusinessNotAllowException.badParamsException(String.format(
                            "无效的矩形边参数:%s", edgesValue
                    ));
                }
            }else if(ProcessParamMetaType.LINES == type){
                var linesValue = castOrNull(get("lines"), Collection.class);
                if (linesValue == null) {
                    throw BusinessNotAllowException.badParamsException(String.format(
                            "无效的LINES参数:%s", get("lines")
                    ));
                }
                var lines = new ArrayList<LinesParam.Line>();
                for (Object lineValue : linesValue) {
                    var lineMap = castOrNull(lineValue, Map.class);
                    if(lineMap == null) {
                        throw BusinessNotAllowException.badParamsException(String.format(
                                "无效的直线参数:%s", get("lineValue")
                        ));
                    }
                    var startValue = castOrNull(lineMap.get("start"), Map.class);
                    var endValue = castOrNull(lineMap.get("end"), Map.class);
                    if(startValue == null || endValue == null) {
                        throw BusinessNotAllowException.badParamsException(String.format(
                                "无效的start或者end参数:start=>%s，end=>%s", lineMap.get("start"), lineMap.get("end")
                        ));
                    }
                    var startXValue = startValue.get("x");
                    var startYValue = startValue.get("y");
                    var endXValue = endValue.get("x");
                    var endYValue = endValue.get("y");
                    if(!(startXValue instanceof Number) ||
                            !(startYValue instanceof Number) ||
                            !(endXValue instanceof Number) ||
                            !(endYValue instanceof Number)){
                        throw BusinessNotAllowException.badParamsException(String.format(
                                "无效的start或者end参数:start=>%s，end=>%s", lineMap.get("start"), lineMap.get("end")
                        ));
                    }
                    var line = new LinesParam.Line();
                    line.setStart(new Point2D(((Number)startXValue).floatValue(), ((Number)startYValue).floatValue()));
                    line.setEnd(new Point2D(((Number)endXValue).floatValue(), ((Number)endYValue).floatValue()));
                    lines.add(line);
                }
                param = new LinesParam(lines);
            }

            param.setProcessParamMetaId((String) get("processParamMetaId"));
            var processParamMetaSnapshot = get("processParamMetaSnapshot");
            if(!(processParamMetaSnapshot instanceof Map<?,?> processParamMetaSnapshotMap)){
                throw BusinessNotAllowException.badParamsException("无效的工艺参数快照");
            }

            String name = (String) processParamMetaSnapshotMap.get("name");
            String presetTypeStr = (String) processParamMetaSnapshotMap.get("presetType");
            ProcessParam.ProcessParamMetaSnapshot snapshot = new ProcessParam.ProcessParamMetaSnapshot(
                    name,ProcessParamMetaPresetType.valueOf(presetTypeStr)
            );
            param.setProcessParamMetaSnapshot(snapshot);
            return param;
        }

        private  <T> T castOrNull(Object o, Class<T> type) {
            return type.isInstance(o) ? type.cast(o) : null;
        }

        public static ProcessParamDTO fromDO(ProcessParam processParam) {
            if(processParam==null){
                return null;
            }
            ProcessParamDTO dto = new ProcessParamDTO();
            switch (processParam) {
                case AccessoryParam accessoryParam -> {
                    dto.put("type", ProcessParamMetaType.ACC);
                    dto.put("accessoryId", accessoryParam.getAccessoryId());
                    dto.put("accessorySnapshot", accessoryParam.getAccessorySnapshot());
                }
                case HoleParam holeParam -> {
                    dto.put("type", ProcessParamMetaType.HOLE);
                    dto.put("points", holeParam.getPoints());
                }
                case SliceParam sliceParam -> {
                    dto.put("type", ProcessParamMetaType.SLICE);
                    dto.put("xs", sliceParam.getXs());
                    dto.put("ys", sliceParam.getYs());
                }
                case FileAssetParam fileAssetParam -> {
                    dto.put("type", ProcessParamMetaType.ASSET);
                    dto.put("file", fileAssetParam.getFile());
                }
                case PaddingParam paddingParam -> {
                    dto.put("type", ProcessParamMetaType.PADDING);
                    dto.put("left", paddingParam.getLeft());
                    dto.put("top", paddingParam.getTop());
                    dto.put("right", paddingParam.getRight());
                    dto.put("bottom", paddingParam.getBottom());
                }
                case RectEdgeSelectionParam rectEdgeSelectionParam -> {
                    dto.put("type", ProcessParamMetaType.RECT_EDGE_SELECTION);
                    dto.put("edges", rectEdgeSelectionParam.getEdges());
                }
                case LinesParam linesParam -> {
                    dto.put("type", ProcessParamMetaType.LINES);
                    dto.put("lines", linesParam.getLines());
                }
                default -> {
                }
            }
            dto.put("processParamMetaId", processParam.getProcessParamMetaId());
            dto.put("processParamMetaSnapshot", processParam.getProcessParamMetaSnapshot());
            return dto;
        }
    }

    public static class ProcessParamConfigDTO {
        private ProcessParamDTO param;
        private boolean customizable;

        public ProcessParamDTO getParam() {
            return param;
        }

        public void setParam(ProcessParamDTO param) {
            this.param = param;
        }

        public boolean isCustomizable() {
            return customizable;
        }

        public void setCustomizable(boolean customizable) {
            this.customizable = customizable;
        }

        public ProcessParamConfig toDO(){
            ProcessParamConfig processParamConfig = new ProcessParamConfig();
            processParamConfig.setCustomizable(customizable);
            if(param!=null){
                processParamConfig.setParam(param.toDO());
            }
            return processParamConfig;
        }

        public static ProcessParamConfigDTO fromDO(ProcessParamConfig processParamConfig) {
            if(processParamConfig==null){
                return null;
            }
            ProcessParamConfigDTO dto = new ProcessParamConfigDTO();
            dto.setCustomizable(processParamConfig.isCustomizable());
            dto.setParam(ProcessParamDTO.fromDO(processParamConfig.getParam()));
            return dto;
        }

    }

    public static class ProcessDTO {
        private String processMetaId;
        private Process.ProcessMetaSnapshot processMetaSnapshot;
        private ProcessDTO next;
        private List<ProcessParamConfigDTO> paramConfigs;

        public String getProcessMetaId() {
            return processMetaId;
        }

        public void setProcessMetaId(String processMetaId) {
            this.processMetaId = processMetaId;
        }

        public Process.ProcessMetaSnapshot getProcessMetaSnapshot() {
            return processMetaSnapshot;
        }

        public void setProcessMetaSnapshot(Process.ProcessMetaSnapshot processMetaSnapshot) {
            this.processMetaSnapshot = processMetaSnapshot;
        }

        public ProcessDTO getNext() {
            return next;
        }

        public void setNext(ProcessDTO next) {
            this.next = next;
        }

        public List<ProcessParamConfigDTO> getParamConfigs() {
            return paramConfigs;
        }

        public void setParamConfigs(List<ProcessParamConfigDTO> paramConfigs) {
            this.paramConfigs = paramConfigs;
        }

        public Process toDO(){
            Process process = new Process();
            process.setProcessMetaId(processMetaId);
            process.setProcessMetaSnapshot(processMetaSnapshot);
            if(next!=null){
                process.setNext(next.toDO());
            }
            if(paramConfigs!=null && !paramConfigs.isEmpty()){
                process.setParamConfigs(paramConfigs.stream().map(ProcessParamConfigDTO::toDO).toList());
            }
            return process;
        }

        public static ProcessDTO fromDO(Process process) {
            if(process==null){
                return null;
            }
            ProcessDTO dto = new ProcessDTO();
            dto.setProcessMetaId(process.getProcessMetaId());
            dto.setProcessMetaSnapshot(process.getProcessMetaSnapshot());
            dto.setNext(ProcessDTO.fromDO(process.getNext()));
            if(process.getParamConfigs()!=null){
                dto.setParamConfigs(process.getParamConfigs().stream().map(ProcessParamConfigDTO::fromDO).toList());
            }
            return dto;
        }
    }

    public static class ProcessFlowDTO {
        private ProcessDTO rootProcess;

        public ProcessDTO getRootProcess() {
            return rootProcess;
        }

        public void setRootProcess(ProcessDTO rootProcess) {
            this.rootProcess = rootProcess;
        }

        public ProcessFlow toDO(){
            ProcessFlow processFlow = new ProcessFlow();
            if(rootProcess!=null){
                processFlow.setRootProcess(rootProcess.toDO());
            }
            return processFlow;
        }

        public static ProcessFlowDTO fromDO(ProcessFlow processFlow){
            if(processFlow == null){
                return null;
            }
            ProcessFlowDTO dto = new ProcessFlowDTO();
            dto.setRootProcess(ProcessDTO.fromDO(processFlow.getRootProcess()));
            return dto;
        }
    }


    private MaterialConfig materialConfig;
    private ProcessFlowDTO processFlow;

    public MaterialConfig getMaterialConfig() {
        return materialConfig;
    }

    public void setMaterialConfig(MaterialConfig materialConfig) {
        this.materialConfig = materialConfig;
    }

    public ProcessFlowDTO getProcessFlow() {
        return processFlow;
    }

    public void setProcessFlow(ProcessFlowDTO processFlow) {
        this.processFlow = processFlow;
    }

    public MTOProductSpec toDO(){
        MTOProductSpec mtoProductSpec = new MTOProductSpec();
        mtoProductSpec.setMaterialConfig(materialConfig);
        if(processFlow!=null){
            mtoProductSpec.setProcessFlow(processFlow.toDO());
        }
        return  mtoProductSpec;
    }

    public static ProductSpecDTO fromDO(MTOProductSpec mtoProductSpec) {
        if(mtoProductSpec==null){
            return null;
        }
        ProductSpecDTO dto = new ProductSpecDTO();
        dto.put("materialConfig",mtoProductSpec.getMaterialConfig());
        dto.put("processFlow",ProcessFlowDTO.fromDO(mtoProductSpec.getProcessFlow()));
        return dto;
    }
}
