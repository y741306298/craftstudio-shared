package com.piliofpala.craftstudio.shared.domain.admin.permission.service;

import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.AdminPermissionRepository;
import com.piliofpala.craftstudio.shared.domain.admin.policy.entity.AdminPolicy;
import com.piliofpala.craftstudio.shared.domain.admin.policy.vo.AdminPolicyStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限领域服务,封装跨权限实体的集合级领域操作。
 */
public class AdminPermissionDomainService {

    private final AdminPermissionRepository adminPermissionRepository;

    public AdminPermissionDomainService(AdminPermissionRepository adminPermissionRepository) {
        this.adminPermissionRepository = adminPermissionRepository;
    }

    /**
     * 聚合给定策略集合中所有 statement 引用的权限id,批量加载权限并构建 id→permissionCode 映射.
     */
    public Map<String, String> resolvePermissionIdToCode(Collection<AdminPolicy> policies) {
        if (policies == null || policies.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<String> allPermissionIds = policies.stream()
                .map(AdminPolicy::getAdminPolicyStatements)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .map(AdminPolicyStatement::getAdminPermissionIds)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
        if (allPermissionIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, AdminPermission> permissionMap = adminPermissionRepository.load().stream()
                .filter(p -> allPermissionIds.contains(p.getId()))
                .collect(Collectors.toMap(AdminPermission::getId, p -> p));
        return permissionMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().toPermissionCode()));
    }
}
