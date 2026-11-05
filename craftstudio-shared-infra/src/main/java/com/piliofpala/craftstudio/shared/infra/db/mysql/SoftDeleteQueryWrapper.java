package com.piliofpala.craftstudio.shared.infra.db.mysql;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

public class SoftDeleteQueryWrapper<T> extends QueryWrapper<T> {
    public final static String DELETED_AT = "delete_at";

    public SoftDeleteQueryWrapper() {
        this.isNull(DELETED_AT);
    }

    public SoftDeleteQueryWrapper(T entity) {
        super(entity);
        this.isNull(DELETED_AT);
    }

    public SoftDeleteQueryWrapper(Class<T> entityClass) {
        super(entityClass);
        this.isNull(DELETED_AT);
    }

    public SoftDeleteQueryWrapper(T entity, String... columns) {
        super(entity, columns);
        this.isNull(DELETED_AT);
    }
}
