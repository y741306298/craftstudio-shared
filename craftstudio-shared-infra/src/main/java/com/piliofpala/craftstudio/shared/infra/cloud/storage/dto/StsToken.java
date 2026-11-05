package com.piliofpala.craftstudio.shared.infra.cloud.storage.dto;

import lombok.Data;

@Data
public class StsToken {
    private String accessKeyId;
    private String accessKeySecret;
    private String securityToken;
    private String expiration;
}
