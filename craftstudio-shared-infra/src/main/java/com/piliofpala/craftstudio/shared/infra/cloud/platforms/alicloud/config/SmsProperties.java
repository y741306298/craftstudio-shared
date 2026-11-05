package com.piliofpala.craftstudio.shared.infra.cloud.platforms.alicloud.config;

import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
public class SmsProperties {
    private String region;
    private String endpoint;
    private String signName;// 品赋阳光
    private String templateCode;// SMS_463594340
    private String debugVerificationCode;// d5n9t2
}
