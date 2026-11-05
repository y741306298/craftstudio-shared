package com.piliofpala.craftstudio.shared.infra.dal.admin;

import com.piliofpala.craftstudio.shared.domain.admin.policy.entity.AdminPolicy;
import com.piliofpala.craftstudio.shared.domain.admin.policy.repository.AdminPolicyRepository;
import com.piliofpala.craftstudio.shared.infra.dal.base.JsonResourceRepositoryImp;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
public class AdminPolicyRepositoryImp extends JsonResourceRepositoryImp<AdminPolicy> implements AdminPolicyRepository {

    @Override
    protected String classpathLocation() {
        return "classpath:json/permissionPolicy.json";
    }

    @Override
    protected String resourceDesc() {
        return "权限策略";
    }

    @Override
    protected List<AdminPolicy> loadFromResource() {
        return new ArrayList<>(Arrays.asList(readValue(AdminPolicy[].class)));
    }
}
