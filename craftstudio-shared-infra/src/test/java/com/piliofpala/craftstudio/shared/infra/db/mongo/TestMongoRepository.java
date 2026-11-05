package com.piliofpala.craftstudio.shared.infra.db.mongo;

import com.piliofpala.craftstudio.shared.infra.dal.base.MongoBaseRepositoryImp;
import com.piliofpala.craftstudio.shared.infra.db.StringIDPO;
import com.piliofpala.craftstudio.shared.infra.db.StringIDEntity;
import org.springframework.stereotype.Repository;


@Repository
public class TestMongoRepository extends MongoBaseRepositoryImp<String, StringIDEntity, StringIDPO> {

    @Override
    public Class<StringIDPO> poClass() {
        return StringIDPO.class;
    }
}
