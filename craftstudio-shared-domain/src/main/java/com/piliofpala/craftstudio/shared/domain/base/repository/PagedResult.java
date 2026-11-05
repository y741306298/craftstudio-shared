package com.piliofpala.craftstudio.shared.domain.base.repository;

import java.util.Collection;

public record PagedResult<T>(
        Collection<T> items,
        long total,
        long size,
        long current
) {
    public <M> PagedResult<M> map(Collection<M> mapItems){
        return new PagedResult<>(mapItems, total, size, current);
    }
}
