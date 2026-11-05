package com.piliofpala.craftstudio.shared.domain.admin.group.entity;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;

import java.util.HashSet;
import java.util.Set;

public class AdminGroup extends BaseEntity<String> {
    private String name;
    private String desc;
    private Set<String> adminPolicyIds = new HashSet<>();

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Set<String> getAdminPolicyIds() {
        return adminPolicyIds;
    }

    public void setAdminPolicyIds(Set<String> adminPolicyIds) {
        this.adminPolicyIds = adminPolicyIds;
    }

    public void addAdminPolicyIds(Set<String> policyIds) {
        if (adminPolicyIds == null) {
            adminPolicyIds = new HashSet<>();
        }
        if (policyIds != null) {
            adminPolicyIds.addAll(policyIds);
        }
    }

    public void removeAdminPolicyIds(Set<String> policyIds) {
        if (adminPolicyIds != null) {
            adminPolicyIds.removeAll(policyIds);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
