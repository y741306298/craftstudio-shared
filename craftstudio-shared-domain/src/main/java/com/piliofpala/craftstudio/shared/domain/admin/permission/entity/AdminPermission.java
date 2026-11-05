package com.piliofpala.craftstudio.shared.domain.admin.permission.entity;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;

public class AdminPermission extends BaseEntity<String> {
    public static final String ALL_PERMISSION_CODE = "*:*:*";

    private String service;
    private String resource;
    private String action;
    private String desc;

    public String toPermissionCode() {
        return service + ":" + resource + ":" + action;
    }

    /**
     * 由权限码 service:resource:action 构造 AdminPermission,与 toPermissionCode 互逆。
     * 格式非法时抛 BadParamsException,不设置 desc,由调用方按场景填充.
     */
    public static AdminPermission fromPermissionCode(String permissionCode) {
        if (permissionCode == null || permissionCode.isEmpty()) {
            throw BusinessNotAllowException.badParamsException("权限码不能为空");
        }
        String[] parts = permissionCode.split(":", -1);
        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) {
            throw BusinessNotAllowException.badParamsException("非法权限码格式: " + permissionCode);
        }
        AdminPermission permission = new AdminPermission();
        permission.setService(parts[0]);
        permission.setResource(parts[1]);
        permission.setAction(parts[2]);

        if (permissionCode.equals(ALL_PERMISSION_CODE)) {
            permission.setDesc("所有操作的权限");
        }
        return permission;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

}
