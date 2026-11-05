package com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
public class OssProperties {
    private String region;
    private String endpoint;
    private String internalEndpoint;
    private String rawBucket;
    private String smallBucket;
    private String largeBucket;
    private String callbackUrl;
}
