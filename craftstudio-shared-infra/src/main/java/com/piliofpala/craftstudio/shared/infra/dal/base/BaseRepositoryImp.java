package com.piliofpala.craftstudio.shared.infra.dal.base;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.domain.base.repository.BaseRepository;

public abstract class BaseRepositoryImp<ID, DO extends BaseEntity<ID>, PO extends BasePO<ID, DO>> implements BaseRepository<ID, DO> {
    /**
     * 子类可以重写该方法，自定义是否开启软删除
     * @return
     */
    protected boolean softDeleteMode() {
        return false;
    }

    protected abstract <S> S sortBy();
}
