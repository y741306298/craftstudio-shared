package com.piliofpala.craftstudio.shared.domain.admin.policy.vo;

import java.util.HashSet;
import java.util.Set;

public class AdminPolicyStatement {
    /**
     * 权限策略,默认为Deny
     */
    private PolicyEnum effect = PolicyEnum.Deny;
    private Set<String> adminPermissionIds = new HashSet<>() ;

    public Set<String> getAdminPermissionIds() {
        return adminPermissionIds;
    }

    public void setAdminPermissionIds(Set<String> adminPermissionIds) {
        this.adminPermissionIds = adminPermissionIds;
    }

    public PolicyEnum getEffect() {
        return effect;
    }

    public void setEffect(PolicyEnum effect) {
        this.effect = effect;
    }

    /**
     * 规则 Deny优先
     */
    public enum PolicyEnum {
        Allow,
        Deny
    }
}
