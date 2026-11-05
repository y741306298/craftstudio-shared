package com.piliofpala.craftstudio.shared.infra.dal.admin;

import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.PermissionTreeRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.vo.PermissionTree;
import com.piliofpala.craftstudio.shared.infra.dal.base.JsonResourceRepositoryImp;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PermissionTreeRepositoryImp extends JsonResourceRepositoryImp<PermissionTree> implements PermissionTreeRepository {

    @Override
    protected String classpathLocation() {
        return "classpath:json/permissionTree.json";
    }

    @Override
    protected String resourceDesc() {
        return "权限树";
    }

    @Override
    protected List<PermissionTree> loadFromResource() {
        return List.of(readValue(PermissionTree.class));
    }
}
