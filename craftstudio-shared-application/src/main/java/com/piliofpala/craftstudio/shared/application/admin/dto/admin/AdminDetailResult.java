package com.piliofpala.craftstudio.shared.application.admin.dto.admin;

import com.piliofpala.craftstudio.shared.application.admin.dto.group.AdminGroupResult;
import com.piliofpala.craftstudio.shared.application.admin.dto.permission.AdminPermissionResult;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class AdminDetailResult extends AdminDTO {
    private List<AdminPermissionResult> adminPermissions;
    private List<AdminGroupResult> adminGroups;

    public static AdminDetailResult fromDO(Admin admin,
                                           Map<String, AdminPermission> permissionMap,
                                           Set<AdminGroup> groupMap) {
        AdminDetailResult dto = new AdminDetailResult();
        dto.setId(admin.getId());
        dto.setName(admin.getName());
        dto.setDesc(admin.getDesc());
        dto.setPhone(admin.getPhone());
        dto.setAdminPermissionIds(admin.getAdminPermissionIds());
        dto.setAdminGroupIds(admin.getAdminGroupIds());
        dto.setCreateTime(admin.getCreateTime());
        dto.setUpdateTime(admin.getUpdateTime());
        dto.setAdminPermissions(admin.getAdminPermissionIds().stream()
                .map(permissionMap::get)
                .filter(Objects::nonNull)
                .map(AdminPermissionResult::fromDO)
                .collect(Collectors.toList()));
        dto.setAdminGroups(groupMap.stream()
                .filter(Objects::nonNull)
                .map(AdminGroupResult::fromDO)
                .collect(Collectors.toList()));
        return dto;
    }

    public List<AdminPermissionResult> getAdminPermissions() {
        return adminPermissions;
    }

    public void setAdminPermissions(List<AdminPermissionResult> adminPermissions) {
        this.adminPermissions = adminPermissions;
    }

    public List<AdminGroupResult> getAdminGroups() {
        return adminGroups;
    }

    public void setAdminGroups(List<AdminGroupResult> adminGroups) {
        this.adminGroups = adminGroups;
    }
}
