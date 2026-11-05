package com.piliofpala.craftstudio.shared.infra.db;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class StringIDEntity extends BaseEntity<String> {
    private String code = "1";
    private String name;

}
