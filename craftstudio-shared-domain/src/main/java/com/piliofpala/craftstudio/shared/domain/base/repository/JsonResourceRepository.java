package com.piliofpala.craftstudio.shared.domain.base.repository;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;

import java.util.List;
import java.util.Set;

/**
 * json资源加载的repository, 用于加载json文件中的数据
 * @param <E> 实体类型
 */
public interface JsonResourceRepository<E extends BaseEntity<String>> {
    List<E> load();

    E findById(String id);

    Set<E> findByIds(Set<String> ids);
}
