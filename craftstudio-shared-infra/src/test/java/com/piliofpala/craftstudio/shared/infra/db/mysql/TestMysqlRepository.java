package com.piliofpala.craftstudio.shared.infra.db.mysql;

import com.piliofpala.craftstudio.shared.infra.dal.base.MysqlBaseRepositoryImp;
import com.piliofpala.craftstudio.shared.infra.db.LongIDEntity;
import com.piliofpala.craftstudio.shared.infra.db.LongIDPO;
import org.springframework.stereotype.Repository;


@Repository
public class TestMysqlRepository extends MysqlBaseRepositoryImp<Long, LongIDEntity, LongIDPO> {

    @Override
    public Class<LongIDPO> poClass() {
        return LongIDPO.class;
    }
}
