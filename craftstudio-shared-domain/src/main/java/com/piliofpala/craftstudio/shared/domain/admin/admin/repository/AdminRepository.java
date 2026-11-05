package com.piliofpala.craftstudio.shared.domain.admin.admin.repository;

import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.base.repository.BaseRepository;

import java.util.Set;

public interface AdminRepository extends BaseRepository<String, Admin> {
    boolean existByAdminGroupIds(Set<String> groupIds);

    boolean existByPhone(String phone);

    boolean existByName(String name);

    boolean existByNameAndNotId(String name, String id);

    boolean existByPhoneAndNotId(String phone, String id);

    Admin findByName(String name);
}
