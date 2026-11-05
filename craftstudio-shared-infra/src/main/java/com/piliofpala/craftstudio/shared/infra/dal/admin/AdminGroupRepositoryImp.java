package com.piliofpala.craftstudio.shared.infra.dal.admin;

import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.group.repository.AdminGroupRepository;
import com.piliofpala.craftstudio.shared.infra.dal.base.JsonResourceRepositoryImp;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
public class AdminGroupRepositoryImp extends JsonResourceRepositoryImp<AdminGroup> implements AdminGroupRepository {

    @Override
    protected String classpathLocation() {
        return "classpath:json/permissionGroup.json";
    }

    @Override
    protected String resourceDesc() {
        return "权限组";
    }

    @Override
    protected List<AdminGroup> loadFromResource() {
        return new ArrayList<>(Arrays.asList(readValue(AdminGroup[].class)));
    }
}
