package com.piliofpala.craftstudio.shared.application.admin.dto.admin;


import java.util.Set;

/**
 * 将Group分配/移除管理员DTO
 */
public class AssignGroupToAdminDTO {
    private String id;
    private Set<String> groupIds;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Set<String> getGroupIds() {
        return groupIds;
    }

    public void setGroupIds(Set<String> groupIds) {
        this.groupIds = groupIds;
    }
}
