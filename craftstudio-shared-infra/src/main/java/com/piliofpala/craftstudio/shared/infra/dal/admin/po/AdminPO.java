package com.piliofpala.craftstudio.shared.infra.dal.admin.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.infra.dal.base.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
@Document(collection = "admin")
public class AdminPO extends BasePO<String, Admin> {
    private String name;
    private String desc;
    private String phone;
    private String password;
    private Set<String> adminPermissionIds;
    private Set<String> adminGroupIds;

    @Override
    public Admin toDO() {
        Admin admin = new Admin();
        copyBaseFieldsToDO(admin);
        admin.setName(name);
        admin.setDesc(desc);
        admin.setPhone(phone);
        admin.setPassword(password);
        admin.addAdminPermissionIds(adminPermissionIds);
        admin.addAdminGroupIds(adminGroupIds);
        return admin;
    }

    @Override
    public BasePO<String, Admin> fromDO(Admin admin) {
        name = admin.getName();
        desc = admin.getDesc();
        phone = admin.getPhone();
        password = admin.getPassword();
        adminPermissionIds = admin.getAdminPermissionIds();
        adminGroupIds = admin.getAdminGroupIds();
        copyBaseFieldsFromDO(admin);
        return this;
    }
}
