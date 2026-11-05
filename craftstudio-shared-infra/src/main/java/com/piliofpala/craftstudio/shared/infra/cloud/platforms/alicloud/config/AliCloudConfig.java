package com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ali-cloud")
public class AliCloudConfig {
    private String accessKeyId;
    private String accessKeySecret;
    private final StsProperties sts;
    private final OssProperties oss;
    private final SmsProperties sms;
    private final AddrpProperties addrp;
}
