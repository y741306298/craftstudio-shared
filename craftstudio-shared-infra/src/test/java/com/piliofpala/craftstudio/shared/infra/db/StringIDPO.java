package com.piliofpala.craftstudio.shared.infra.db;

import com.baomidou.mybatisplus.annotation.TableName;
import com.piliofpala.craftstudio.shared.infra.dal.base.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("`test_entity`")
@Document(collection = "test_entity")
public class StringIDPO extends BasePO<String, StringIDEntity> {
    private String code;
    private String name;
    @Override
    public StringIDEntity toDO() {
        StringIDEntity entity = new StringIDEntity();
        copyBaseFieldsToDO(entity);
        entity.setName(name);
        return entity;
    }

    @Override
    public BasePO<String, StringIDEntity> fromDO(StringIDEntity _do) {
        name = _do.getName();
        code = _do.getCode();
        return this;
    }
}
