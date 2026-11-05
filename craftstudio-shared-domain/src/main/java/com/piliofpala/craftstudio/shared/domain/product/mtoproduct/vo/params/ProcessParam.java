package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params;

import com.piliofpala.craftstudio.shared.domain.product.processmeta.ProcessParamMetaPresetType;

public abstract class ProcessParam {
    public static class ProcessParamMetaSnapshot {
        private String name;
        private ProcessParamMetaPresetType presetType;
        public ProcessParamMetaSnapshot() {
        }

        public ProcessParamMetaSnapshot(String name, ProcessParamMetaPresetType presetType) {
            this.name = name;
            this.presetType = presetType;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public ProcessParamMetaPresetType getPresetType() {
            return presetType;
        }

        public void setPresetType(ProcessParamMetaPresetType presetType) {
            this.presetType = presetType;
        }

        public boolean isPresetType(ProcessParamMetaPresetType type) {
            return type == presetType;
        }
    }
    private String processParamMetaId;
    private ProcessParamMetaSnapshot processParamMetaSnapshot;

    public String getProcessParamMetaId() {
        return processParamMetaId;
    }

    public void setProcessParamMetaId(String processParamMetaId) {
        this.processParamMetaId = processParamMetaId;
    }

    public ProcessParamMetaSnapshot getProcessParamMetaSnapshot() {
        return processParamMetaSnapshot;
    }

    public void setProcessParamMetaSnapshot(ProcessParamMetaSnapshot processParamMetaSnapshot) {
        this.processParamMetaSnapshot = processParamMetaSnapshot;
    }
}
