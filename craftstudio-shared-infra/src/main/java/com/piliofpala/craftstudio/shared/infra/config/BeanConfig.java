package com.piliofpala.craftstudio.shared.infra.config;

import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.admin.admin.service.AdminDomainService;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.AdminPermissionRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.service.AdminPermissionDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public AdminDomainService adminPermissionDomainService(AdminRepository adminRepository) {
        return new AdminDomainService(adminRepository);
    }

    @Bean
    public AdminPermissionDomainService adminPersissionService(AdminPermissionRepository adminPermissionRepository) {
        return new AdminPermissionDomainService(adminPermissionRepository);
    }
}
