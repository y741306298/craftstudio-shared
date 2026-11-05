package com.piliofpala.craftstudio.shared.domain.admin.admin.entity;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;

import java.util.HashSet;
import java.util.Set;


public class Admin extends BaseEntity<String> {
    private String name;
    private String desc;
    private String phone;
    private String password;
    private Set<String> adminPermissionIds = new HashSet<>();
    private Set<String> adminGroupIds = new HashSet<>();

    public static Admin createSuperAdmin(String name, String hashedPassword, Set<String> permissionIds) {
        Admin admin = new Admin();
        admin.setName(name);
        admin.setPassword(hashedPassword);
        if (permissionIds != null) {
            admin.addAdminPermissionIds(permissionIds);
        }
        return admin;
    }

    public void addAdminGroupIds(Set<String> groupIds) {
        if (adminGroupIds == null) {
            adminGroupIds = new HashSet<>();
        }
        if (groupIds != null) {
            adminGroupIds.addAll(groupIds);
        }
    }

    public void addAdminPermissionIds(Set<String> adminPermissionIds) {
        if (this.adminPermissionIds == null) {
            this.adminPermissionIds = new HashSet<>();
        }
        if (adminPermissionIds != null) {
            this.adminPermissionIds.addAll(adminPermissionIds);
        }
    }

    public void removeAdminPermissionIds(Set<String> adminPermissionIds) {
        if (adminPermissionIds != null) {
            this.adminPermissionIds.removeAll(adminPermissionIds);
        }
    }

    public void removeAdminGroupIds(Set<String> adminGroupIds) {
        if (this.adminGroupIds != null) {
            this.adminGroupIds.removeAll(adminGroupIds);
        }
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<String> getAdminPermissionIds() {
        if (adminPermissionIds == null) {
            adminPermissionIds = new HashSet<>();
        }
        return adminPermissionIds;
    }

    public Set<String> getAdminGroupIds() {
        if (adminGroupIds == null) {
            adminGroupIds = new HashSet<>();
        }
        return adminGroupIds;
    }

    public void setAdminGroupIds(Set<String> adminGroupIds) {
        this.adminGroupIds = adminGroupIds;
    }

    public void setAdminPermissionIds(Set<String> adminPermissionIds) {
        this.adminPermissionIds = adminPermissionIds;
    }
}
