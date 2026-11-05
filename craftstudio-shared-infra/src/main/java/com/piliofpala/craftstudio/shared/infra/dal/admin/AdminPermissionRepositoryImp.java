package com.piliofpala.craftstudio.shared.infra.dal.admin;

import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.AdminPermissionRepository;
import com.piliofpala.craftstudio.shared.infra.dal.base.JsonResourceRepositoryImp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
public class AdminPermissionRepositoryImp extends JsonResourceRepositoryImp<AdminPermission> implements AdminPermissionRepository {

    @Override
    protected String classpathLocation() {
        return "classpath:json/permissionList.json";
    }

    @Override
    protected String resourceDesc() {
        return "权限列表";
    }

    @Override
    protected List<AdminPermission> loadFromResource() {
        AdminPermission[] permissions = readValue(AdminPermission[].class);
        for (AdminPermission p : permissions) {
            p.setId(p.toPermissionCode());
        }
        return new ArrayList<>(Arrays.asList(permissions));
    }


    @Override
    public AdminPermission findByPermissionCode(String permissionCode) {
        if (StringUtils.isBlank(permissionCode)) {
            return null;
        }
        return load().stream()
                .filter(p -> permissionCode.equals(p.toPermissionCode()))
                .findFirst()
                .orElse(null);
    }
}
