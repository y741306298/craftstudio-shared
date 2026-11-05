package com.piliofpala.craftstudio.shared.infra.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "craftstudio.super-admin")
public class SuperAdminProperties {
    private String name;
    private String password;
}
