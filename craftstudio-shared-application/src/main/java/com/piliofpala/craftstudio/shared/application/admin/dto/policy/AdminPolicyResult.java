package com.piliofpala.craftstudio.shared.application.admin.dto.policy;

import com.piliofpala.craftstudio.shared.domain.admin.policy.entity.AdminPolicy;
import com.piliofpala.craftstudio.shared.domain.admin.policy.vo.AdminPolicyStatement;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理员策略查询结果
 */
public class AdminPolicyResult {
    private String id;
    private String name;
    private String desc;
    private Set<AdminStatementResult> adminStatementResults = new HashSet<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Set<AdminStatementResult> getAdminStatementResults() {
        if (adminStatementResults == null) {
            adminStatementResults = new HashSet<>();
        }
        return adminStatementResults;
    }

    public void setAdminStatementResults(Set<AdminStatementResult> adminStatementResults) {
        this.adminStatementResults = adminStatementResults;
    }

    public static AdminPolicyResult fromDO(AdminPolicy adminPolicy, Map<String, String> permissionIdToCode) {
        AdminPolicyResult result = new AdminPolicyResult();
        result.setId(adminPolicy.getId());
        result.setName(adminPolicy.getName());
        result.setDesc(adminPolicy.getDesc());
        result.setAdminStatementResults(
                adminPolicy.getAdminPolicyStatements().stream()
                        .map(stmt -> AdminStatementResult.fromDO(stmt, permissionIdToCode))
                        .collect(Collectors.toSet())
        );
        return result;
    }

    public static class AdminStatementResult {
        private AdminPolicyStatement.PolicyEnum effect;
        private Set<String> permissionIds;

        public AdminPolicyStatement.PolicyEnum getEffect() {
            return effect;
        }

        public void setEffect(AdminPolicyStatement.PolicyEnum effect) {
            this.effect = effect;
        }

        public Set<String> getPermissionIds() {
            return permissionIds;
        }

        public void setPermissionIds(Set<String> permissionIds) {
            this.permissionIds = permissionIds;
        }

        public static AdminStatementResult fromDO(AdminPolicyStatement statement, Map<String, String> permissionIdToCode) {
            AdminStatementResult result = new AdminStatementResult();
            result.setEffect(statement.getEffect());
            result.setPermissionIds(
                    statement.getAdminPermissionIds().stream()
                            .filter(permissionIdToCode::containsKey)
                            .collect(Collectors.toSet())
            );
            return result;
        }
    }
}
