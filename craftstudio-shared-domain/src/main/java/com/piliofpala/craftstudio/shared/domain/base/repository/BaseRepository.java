package com.piliofpala.craftstudio.shared.domain.base.repository;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface BaseRepository<ID, T extends BaseEntity<ID>> {
    //增
    T add(T t);

    /**
     * @param items
     * @return List 保证返回的持久化结果顺序和传入的items顺序一致
     */
    List<T> batchAdd(List<T> items);

    //删
    void delete(T t);
    void batchDeleteByIds(Collection<ID> ids);

    //改
    void update(T t);
    void batchUpdate(List<T> items);

    //查
    T findById(ID id);
    Map<ID,T> findByIds(Collection<ID> ids);
    //分页查询全部记录
    PagedResult<T> pagedList(PagedQuery pagedQuery);
    //按照过滤条件查询全部记录
    List<T> filterList(Map<String, Object> filters);
    //按照过滤条件查询全部记录id
    Set<ID> filterListIds(Map<String, Object> filters);
    //按照条件过滤分页查询记录
    PagedResult<T> filterPagedList(Map<String, Object> filters, PagedQuery pagedQuery);
    //模糊搜索
    PagedResult<T> fuzzyPagedSearch(Map<String, String> searchFilters, PagedQuery pagedQuery);
    //条件过滤 + 模糊搜索
    PagedResult<T> filterAndFuzzySearch(Map<String, Object> filters, Map<String, String> searchFilters, PagedQuery pagedQuery);

    PagedResult<T> uniPagedQuery(UniQuery uniQuery, PagedQuery pagedQuery);


    List<T> all();
    long total();
    long filterTotal(Map<String, Object> filters);
    boolean existById(ID id);
    boolean allExistByIds(Set<ID> ids);
    Map<ID,Boolean> existByIds(Set<ID> ids);
    boolean existByFilter(Map<String, Object> filters);

}
