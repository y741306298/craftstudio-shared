package com.piliofpala.craftstudio.shared.application.admin.dto.group;

import com.piliofpala.craftstudio.shared.application.admin.dto.policy.AdminPolicyResult;
import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.policy.entity.AdminPolicy;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class AdminGroupDetailResult extends AdminGroupResult {
    private List<AdminPolicyResult> adminPolicies;

    public static AdminGroupDetailResult fromDO(AdminGroup adminGroup,
                                                Set<AdminPolicy> policyMap,
                                                Map<String, String> permissionIdToCode) {
        AdminGroupDetailResult dto = new AdminGroupDetailResult();
        dto.setId(adminGroup.getId());
        dto.setName(adminGroup.getName());
        dto.setDesc(adminGroup.getDesc());
        dto.setAdminPolicyIds(adminGroup.getAdminPolicyIds());
        dto.setCreateTime(adminGroup.getCreateTime());
        dto.setUpdateTime(adminGroup.getUpdateTime());
        if (policyMap != null) {
            dto.setAdminPolicies(policyMap.stream()
                    .filter(Objects::nonNull)
                    .map(policy -> AdminPolicyResult.fromDO(policy, permissionIdToCode))
                    .collect(Collectors.toList()));
        } else {
            dto.setAdminPolicies(Collections.emptyList());
        }
        return dto;
    }

    public List<AdminPolicyResult> getAdminPolicies() {
        return adminPolicies;
    }

    public void setAdminPolicies(List<AdminPolicyResult> adminPolicies) {
        this.adminPolicies = adminPolicies;
    }
}
