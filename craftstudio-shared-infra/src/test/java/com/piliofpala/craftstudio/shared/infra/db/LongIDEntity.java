package com.piliofpala.craftstudio.shared.infra.db;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class LongIDEntity extends BaseEntity<Long> {
    private String code = "1";
    private String name;

    public LongIDEntity() {
    }

    public LongIDEntity(String name) {
        this.name = name;
    }
}
