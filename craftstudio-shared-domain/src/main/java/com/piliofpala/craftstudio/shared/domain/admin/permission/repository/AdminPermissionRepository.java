package com.piliofpala.craftstudio.shared.domain.admin.permission.repository;

import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.domain.base.repository.JsonResourceRepository;


public interface AdminPermissionRepository extends JsonResourceRepository<AdminPermission> {
    /**
     * 根据权限编码查找权限
     * @param permissionCode  service:resource:action
     * @return 权限实体
     */
    AdminPermission findByPermissionCode(String permissionCode);
}
