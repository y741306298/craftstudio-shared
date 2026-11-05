package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params;


public class AccessoryParam extends ProcessParam {
    public static class AccessorySnapshot {
        private String name;
        private String presetType;

        public AccessorySnapshot() {
        }

        public AccessorySnapshot(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
    private String accessoryId;
    private AccessorySnapshot accessorySnapshot;

    public AccessoryParam() {
    }

    public AccessoryParam(String accessoryId, AccessorySnapshot accessorySnapshot) {
        this.accessoryId = accessoryId;
        this.accessorySnapshot = accessorySnapshot;
    }

    public String getAccessoryId() {
        return accessoryId;
    }

    public void setAccessoryId(String accessoryId) {
        this.accessoryId = accessoryId;
    }

    public AccessorySnapshot getAccessorySnapshot() {
        return accessorySnapshot;
    }

    public void setAccessorySnapshot(AccessorySnapshot accessorySnapshot) {
        this.accessorySnapshot = accessorySnapshot;
    }
}
