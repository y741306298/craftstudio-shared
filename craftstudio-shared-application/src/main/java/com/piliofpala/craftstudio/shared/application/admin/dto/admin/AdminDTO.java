package com.piliofpala.craftstudio.shared.application.admin.dto.admin;

import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.infra.crypto.HashUtils;

import java.util.Set;

public class AdminDTO extends BaseEntity<String> {
    private String name;
    private String desc;
    private String phone;
    private String password;
    private Set<String> adminPermissionIds;
    private Set<String> adminGroupIds;

    public Admin toDO() {
        Admin admin = new Admin();
        admin.setName(name);
        admin.setDesc(desc);
        admin.setPhone(phone);
        admin.addAdminGroupIds(adminGroupIds);
        admin.addAdminPermissionIds(adminPermissionIds);
        admin.setPassword(HashUtils.SHA256(password));
        admin.setId(getId());
        admin.setCreateTime(getCreateTime());
        admin.setUpdateTime(getUpdateTime());
        return admin;
    }

    public static AdminDTO fromDO(Admin admin) {
        AdminDTO dto = new AdminDTO();
        dto.setId(admin.getId());
        dto.setName(admin.getName());
        dto.setDesc(admin.getDesc());
        dto.setPhone(admin.getPhone());
        dto.setAdminGroupIds(admin.getAdminGroupIds());
        dto.setAdminPermissionIds(admin.getAdminPermissionIds());
        dto.setCreateTime(admin.getCreateTime());
        dto.setUpdateTime(admin.getUpdateTime());
        return dto;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAdminGroupIds(Set<String> adminGroupIds) {
        this.adminGroupIds = adminGroupIds;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setAdminPermissionIds(Set<String> adminPermissionIds) {
        this.adminPermissionIds = adminPermissionIds;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }

    public Set<String> getAdminPermissionIds() {
        return adminPermissionIds;
    }

    public Set<String> getAdminGroupIds() {
        return adminGroupIds;
    }
}
