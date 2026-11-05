package com.piliofpala.craftstudio.shared.infra.db;

import com.baomidou.mybatisplus.annotation.TableName;
import com.piliofpala.craftstudio.shared.infra.dal.base.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("`test_entity`")
public class LongIDPO extends BasePO<Long,LongIDEntity> {
    private String code;
    private String name;

    @Override
    public LongIDEntity toDO() {
        LongIDEntity entity = new LongIDEntity();
        copyBaseFieldsToDO(entity);
        entity.setCode(code);

        entity.setName(name);
        return entity;
    }

    @Override
    public BasePO<Long, LongIDEntity> fromDO(LongIDEntity _do) {
        name = _do.getName();
        code = _do.getCode();
        return this;
    }
}
