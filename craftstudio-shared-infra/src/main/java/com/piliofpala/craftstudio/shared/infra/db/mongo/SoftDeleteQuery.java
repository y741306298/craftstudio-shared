package com.piliofpala.craftstudio.shared.infra.db.mongo;

import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;

/**
 * 软删除查询，自动过滤已删除的记录（deletedAt 为 null 的记录）
 */
public class SoftDeleteQuery extends Query {
    public final static String DELETED_AT = "deleteAt";

    public SoftDeleteQuery(CriteriaDefinition criteriaDefinition) {
        super(criteriaDefinition);
        addCriteria(Criteria.where(DELETED_AT).is(null));
    }

    public SoftDeleteQuery() {
        addCriteria(Criteria.where(DELETED_AT).is(null));
    }
}
