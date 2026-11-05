package com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config;

import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
public class StsProperties {
    private String region;
    private String roleArn;
    private String endpoint;
}
