package com.piliofpala.craftstudio.shared.domain.admin.policy.entity;

import com.piliofpala.craftstudio.shared.domain.admin.policy.vo.AdminPolicyStatement;
import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;

import java.util.HashSet;
import java.util.Set;

public class AdminPolicy extends BaseEntity<String> {
    private String name;
    private String desc;
    private Set<AdminPolicyStatement> adminPolicyStatements = new HashSet<>();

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

    public void addAdminPolicyStatements(Set<AdminPolicyStatement> adminPolicyStatements) {
        if (this.adminPolicyStatements == null) {
            this.adminPolicyStatements = new HashSet<>();
        }
        if(adminPolicyStatements != null){
            this.adminPolicyStatements.addAll(adminPolicyStatements);
        }
    }

    public Set<AdminPolicyStatement> getAdminPolicyStatements() {
        return adminPolicyStatements;
    }

    public void setAdminPolicyStatements(Set<AdminPolicyStatement> adminPolicyStatements) {
        this.adminPolicyStatements = adminPolicyStatements;
    }


}
