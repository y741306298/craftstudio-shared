package com.piliofpala.craftstudio.shared.domain.admin.admin.service;

import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.admin.policy.entity.AdminPolicy;
import com.piliofpala.craftstudio.shared.domain.admin.policy.vo.AdminPolicyStatement;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;

import java.util.*;
import java.util.stream.Collectors;

public class AdminDomainService {

    private final AdminRepository adminRepository;

    public AdminDomainService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * 计算最终有效的权限码集合
     *
     * @param allowedPermissionIds Allowed permission ids
     * @param deniedPermissionIds  Denied permission ids
     * @param adminPolicyMap       当前需要校验的Policy集合
     * @param permissionIdToCode   权限 ID 到权限码的映射，用于展开权限通配符
     * @return 最终有效的权限码集合
     */
    public Set<String> calcEffectivePermissionCodes(Set<String> allowedPermissionIds,
                                                    Set<String> deniedPermissionIds,
                                                    Set<AdminPolicy> adminPolicyMap,
                                                    Map<String, String> permissionIdToCode) {
        Set<String> effectiveAllowedPermissionIds = expandPermissionIds(allowedPermissionIds, permissionIdToCode);

        adminPolicyMap.stream()
                .map(AdminPolicy::getAdminPolicyStatements)
                .flatMap(Collection::stream)
                .forEach(stmt -> collectPermissionIds(stmt, effectiveAllowedPermissionIds, deniedPermissionIds, permissionIdToCode));

        effectiveAllowedPermissionIds.removeAll(deniedPermissionIds);
        return effectiveAllowedPermissionIds.stream()
                .map(permissionIdToCode::get)
                .collect(Collectors.toSet());
    }

    /**
     *
     * @param statement            当前需要校验的PolicyStatement
     * @param allowedPermissionIds 允许的权限ID集合
     * @param deniedPermissionIds  拒绝的权限ID集合
     * @param permissionIdToCode   权限ID到权限码的映射
     */
    private void collectPermissionIds(AdminPolicyStatement statement,
                                      Set<String> allowedPermissionIds,
                                      Set<String> deniedPermissionIds,
                                      Map<String, String> permissionIdToCode) {
        if (statement.getAdminPermissionIds() == null || statement.getAdminPermissionIds().isEmpty()) {
            return;
        }
        Set<String> permissionIds = statement.getAdminPermissionIds();
        if (statement.getEffect() == AdminPolicyStatement.PolicyEnum.Deny) {
            deniedPermissionIds.addAll(expandPermissionIds(permissionIds, permissionIdToCode));
        } else if (statement.getEffect() == AdminPolicyStatement.PolicyEnum.Allow) {
            allowedPermissionIds.addAll(expandPermissionIds(permissionIds, permissionIdToCode));
        }
    }

    /**
     * 展开权限ID集合，将通配符替换为具体权限码
     *
     * @param permissionIds      当前AdminPolicyStatement中声明的权限ID集合
     * @param permissionIdToCode 除通配符以外的所有code集合
     * @return 通配符展开后Permission ID集合
     */
    private Set<String> expandPermissionIds(Set<String> permissionIds, Map<String, String> permissionIdToCode) {
        if (permissionIdToCode == null || permissionIdToCode.isEmpty()) {
            return permissionIds;
        }
        Set<String> expandedIds = new HashSet<>();
        for (String permissionId : permissionIds) {
            String permissionCode = permissionIdToCode.get(permissionId);
            if (permissionCode == null || !permissionCode.contains("*")) {
                expandedIds.add(permissionId);
                continue;
            }
            permissionIdToCode.forEach((candidateId, candidateCode) -> {
                if (!candidateCode.contains("*") && matchesPermission(permissionCode, candidateCode)) {
                    expandedIds.add(candidateId);
                }
            });
        }
        return expandedIds;
    }

    private boolean matchesPermission(String grantedPermission, String declaredPermission) {
        String[] grantedParts = grantedPermission.split(":", -1);
        String[] declaredParts = declaredPermission.split(":", -1);
        if (grantedParts.length != declaredParts.length) {
            return false;
        }
        for (int i = 0; i < grantedParts.length; i++) {
            if (!"*".equals(grantedParts[i]) && !grantedParts[i].equals(declaredParts[i])) {
                return false;
            }
        }
        return true;
    }

    /*
     * 管理员登录验证
     *
     * @param name     用户名
     * @param hashedPassword Hash后的密码
     * @return Admin 管理员信息
     */
    public Admin login(String name, String hashedPassword) {
        Admin admin = adminRepository.findByName(name);
        if (admin == null) {
            throw BusinessNotAllowException.badParamsException("账号错误");
        }

        String expectedPassword = admin.getPassword();
        if (!Objects.equals(expectedPassword, hashedPassword)) {
            throw BusinessNotAllowException.badParamsException("密码错误");
        }
        return admin;
    }

}
