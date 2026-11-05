package com.piliofpala.craftstudio.shared.application.admin.dto.group;

import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;

import java.util.HashSet;
import java.util.Set;

public class AdminGroupResult extends BaseEntity<String> {
    private String name;
    private String desc;
    private Set<String> adminPolicyIds = new HashSet<>();

    public AdminGroup toDo() {
        AdminGroup adminGroup = new AdminGroup();
        adminGroup.setId(getId());
        adminGroup.setName(getName());
        adminGroup.setDesc(getDesc());
        adminGroup.setAdminPolicyIds(getAdminPolicyIds());
        adminGroup.setCreateTime(getCreateTime());
        adminGroup.setUpdateTime(getUpdateTime());
        adminGroup.setId(getId());
        return adminGroup;
    }

    public static AdminGroupResult fromDO(AdminGroup adminGroup) {
        AdminGroupResult dto = new AdminGroupResult();
        dto.setId(adminGroup.getId());
        dto.setName(adminGroup.getName());
        dto.setDesc(adminGroup.getDesc());
        dto.setAdminPolicyIds(adminGroup.getAdminPolicyIds());
        return dto;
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

    public Set<String> getAdminPolicyIds() {
        return adminPolicyIds;
    }

    public void setAdminPolicyIds(Set<String> adminPolicyIds) {
        this.adminPolicyIds = adminPolicyIds;
    }
}
