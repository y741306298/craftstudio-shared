package com.piliofpala.craftstudio.shared.infra.dal.admin;

import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.infra.dal.admin.po.AdminPO;
import com.piliofpala.craftstudio.shared.infra.dal.base.MongoBaseRepositoryImp;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public class AdminRepositoryImp extends MongoBaseRepositoryImp<String, Admin, AdminPO> implements AdminRepository {

    @Override
    public Class<AdminPO> poClass() {
        return AdminPO.class;
    }

    @Override
    public boolean existByAdminGroupIds(Set<String> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return false;
        }
        return mongoTemplate.exists(useQuery(Criteria.where("adminGroupIds").in(groupIds)), poClass());
    }

    @Override
    public boolean existByPhone(String phone){
        return mongoTemplate.exists(useQuery(Criteria.where("phone").is(phone)), poClass());
    }

    @Override
    public boolean existByName(String name){
        return mongoTemplate.exists(useQuery(Criteria.where("name").is(name)), poClass());
    }

    @Override
    public boolean existByNameAndNotId(String name, String id) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        return mongoTemplate.exists(useQuery(Criteria.where("name").is(name).andOperator(Criteria.where("_id").ne(id))), poClass());
    }

    @Override
    public boolean existByPhoneAndNotId(String phone, String id) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return mongoTemplate.exists(useQuery(Criteria.where("phone").is(phone).andOperator(Criteria.where("_id").ne(id))), poClass());
    }

    @Override
    public Admin findByName(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        AdminPO po = mongoTemplate.findOne(useQuery(Criteria.where("name").is(name)), poClass());
        return po == null ? null : po.toDO();
    }
}
