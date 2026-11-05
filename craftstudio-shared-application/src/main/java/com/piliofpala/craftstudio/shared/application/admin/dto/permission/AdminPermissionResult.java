package com.piliofpala.craftstudio.shared.application.admin.dto.permission;

import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;


public class AdminPermissionResult {
    private String id;
    private String service;
    private String resource;
    private String action;
    private String permissionCode;
    private String desc;

    public static AdminPermissionResult fromDO(AdminPermission permission) {
        AdminPermissionResult dto = new AdminPermissionResult();
        dto.id = permission.getId();
        dto.service = permission.getService();
        dto.resource = permission.getResource();
        dto.action = permission.getAction();
        dto.permissionCode = permission.toPermissionCode();
        dto.desc = permission.getDesc();
        return dto;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getPermissionCode() {
        return permissionCode;
    }

    public void setPermissionCode(String permissionCode) {
        this.permissionCode = permissionCode;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
