package com.piliofpala.craftstudio.shared.infra.cloud.storage.dto;

import lombok.Data;

@Data
public class ObjectStorageTempAuthConfig {
    private String bucket;
    private String region;
    private StsToken stsToken;
}
