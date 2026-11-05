package com.piliofpala.craftstudio.shared.application.admin.dto.admin;


import java.util.Set;

/**
 * 将权限分配/移除管理员DTO
 */
public class AssignPermissionToAdminDTO {
    private String id;
    private Set<String> permissionIds;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Set<String> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(Set<String> permissionIds) {
        this.permissionIds = permissionIds;
    }
}
