package com.piliofpala.craftstudio.shared.infra.dal.base;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.domain.base.repository.FieldRange;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.repository.UniQuery;
import com.piliofpala.craftstudio.shared.infra.db.mysql.SoftDeleteQueryWrapper;
import com.piliofpala.craftstudio.shared.infra.exception.DBException;
import org.apache.ibatis.executor.BatchResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;

import java.util.*;
import java.util.stream.Collectors;

public abstract class MysqlBaseRepositoryImp<ID, DO extends BaseEntity<ID>, PO extends BasePO<ID, DO>>
        extends BaseRepositoryImp<ID, DO, PO> {

    /**
     * 子类必须提供PO的Class类型
     */
    public abstract Class<PO> poClass();

    @Autowired
    protected BaseMapper<PO> mapper;

    // ==================== 增 ====================

    @Override
    public DO add(DO _do) {
        PO po = BasePO.fromDO(_do, poClass());
        mapper.insert(po);
        return po.toDO();
    }

    @Override
    public List<DO> batchAdd(List<DO> items) {
        List<PO> pos = items.stream()
                .map(item -> BasePO.fromDO(item, poClass()))
                .toList();
        var batchResults = mapper.insert(pos);
        if(!checkBatchResult(batchResults)){
            throw new DBException("数据录入失败");
        }
        return pos.stream().map(PO::toDO).toList();
    }

    // ==================== 删 ====================

    @Override
    public void delete(DO _do) {
        if(softDeleteMode()) {
            // 软删除：设置 deleteAt 为当前时间
            UpdateWrapper<PO> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", _do.getId());
            updateWrapper.set(SoftDeleteQueryWrapper.DELETED_AT, new Date());
            mapper.update(updateWrapper);
        }else {
            QueryWrapper<PO> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", _do.getId());
            mapper.delete(queryWrapper);
        }
    }

    @Override
    public void batchDeleteByIds(Collection<ID> ids) {
        if(softDeleteMode()) {
            UpdateWrapper<PO> updateWrapper = new UpdateWrapper<>();
            updateWrapper.in("id", ids);
            updateWrapper.set(SoftDeleteQueryWrapper.DELETED_AT, new Date());
            mapper.update(updateWrapper);
        }else {
            mapper.deleteByIds(ids);
        }
    }

    // ==================== 改 ====================

    @Override
    public void update(DO _do) {
        PO po = BasePO.fromDO(_do, poClass());
        mapper.updateById(po);
    }

    @Override
    public void batchUpdate(List<DO> items) {
        if (items.isEmpty()) {
            return;
        }
        var pos = items.stream().map(item -> BasePO.fromDO(item, poClass())).toList();
        mapper.updateById(pos);
    }

    // ==================== 查 ====================

    @Override
    public DO findById(ID id) {
        if(id == null){
            return null;
        }
        QueryWrapper<PO> queryWrapper = useQueryWrapper();
        queryWrapper.eq("id", id);
        var po = mapper.selectOne(queryWrapper);
        if (po == null) {
            return null;
        }
        return po.toDO();
    }

    @Override
    public Map<ID, DO> findByIds(Collection<ID> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashMap<>();
        }
        QueryWrapper<PO> queryWrapper = useQueryWrapper();
        queryWrapper.in("id", ids);
        var pos = mapper.selectList(queryWrapper);
        Map<ID, DO> map = new HashMap<>();
        pos.forEach(po -> map.put(po.getId(), po.toDO()));
        return map;
    }

    @Override
    public PagedResult<DO> pagedList(PagedQuery pagedQuery) {
        Page<PO> page = new Page<>(pagedQuery.getCurrent(), pagedQuery.getSize());
        var pagedResult = mapper.selectPage(page, useQueryWrapper().orderByDesc(sortBy()));
        return new PagedResult<>(
                pagedResult.getRecords().stream().map(PO::toDO).toList(),
                pagedResult.getTotal(),
                pagedResult.getSize(),
                pagedResult.getCurrent()
        );
    }

    @Override
    public List<DO> filterList(Map<String, Object> filters) {
        if (filters == null || filters.isEmpty()) {
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        QueryWrapper<PO> queryWrapper = useQueryWrapper().orderByDesc(sortBy());
        queryWrapper.allEq(filters);
        var pos = mapper.selectList(queryWrapper);
        return pos.stream().map(PO::toDO).toList();
    }

    @Override
    public Set<ID> filterListIds(Map<String, Object> filters) {
        if (filters == null || filters.isEmpty()) {
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        QueryWrapper<PO> queryWrapper = useQueryWrapper().select("id").orderByDesc(sortBy());
        queryWrapper.allEq(filters);

        var pos = mapper.selectList(queryWrapper);
        return pos.stream().map(BasePO::getId).collect(Collectors.toSet());

    }

    @Override
    public PagedResult<DO> filterPagedList(Map<String, Object> filters, PagedQuery pagedQuery) {
        if (filters == null || filters.isEmpty()) {
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        QueryWrapper<PO> queryWrapper = useQueryWrapper().orderByDesc(sortBy());
        queryWrapper.allEq(filters);
        Page<PO> page = new Page<>(pagedQuery.getCurrent(), pagedQuery.getSize());
        var pagedResult = mapper.selectPage(page, queryWrapper);
        return new PagedResult<>(
                pagedResult.getRecords().stream().map(PO::toDO).toList(),
                pagedResult.getTotal(),
                pagedResult.getSize(),
                pagedResult.getCurrent()
        );
    }

    @Override
    public PagedResult<DO> fuzzyPagedSearch(Map<String, String> searchFilters, PagedQuery pagedQuery) {
        if (searchFilters == null || searchFilters.isEmpty()) {
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        QueryWrapper<PO> queryWrapper = useQueryWrapper().orderByDesc(sortBy());
        searchFilters.forEach((queryWrapper::like));
        Page<PO> page = new Page<>(pagedQuery.getCurrent(), pagedQuery.getSize());
        var pagedResult = mapper.selectPage(page, queryWrapper);
        return new PagedResult<>(
                pagedResult.getRecords().stream().map(PO::toDO).toList(),
                pagedResult.getTotal(),
                pagedResult.getSize(),
                pagedResult.getCurrent()
        );
    }

    @Override
    public PagedResult<DO> filterAndFuzzySearch(Map<String, Object> filters, Map<String, String> searchFilters, PagedQuery pagedQuery) {
        QueryWrapper<PO> queryWrapper = useQueryWrapper().orderByDesc(sortBy());
        queryWrapper.allEq(filters);
        searchFilters.forEach((queryWrapper::like));
        Page<PO> page = new Page<>(pagedQuery.getCurrent(), pagedQuery.getSize());
        var pagedResult = mapper.selectPage(page, queryWrapper);
        return new PagedResult<>(
                pagedResult.getRecords().stream().map(PO::toDO).toList(),
                pagedResult.getTotal(),
                pagedResult.getSize(),
                pagedResult.getCurrent()
        );
    }

    @Override
    public PagedResult<DO> uniPagedQuery(UniQuery uniQuery, PagedQuery pagedQuery) {
        QueryWrapper<PO> queryWrapper = useQueryWrapper().orderByDesc(sortBy());
        //精准相等条件
        queryWrapper.allEq(uniQuery.getEqFilters());
        //模糊匹配条件
        uniQuery.getLikeFilters().forEach((queryWrapper::like));
        //包含条件
        uniQuery.getInFilters().forEach((queryWrapper::in));
        //字段范围条件
        for (FieldRange range : uniQuery.getFieldRanges()) {
            if(range.type() == FieldRange.BoundType.MIN) {
                if(range.includeBound()) {
                    queryWrapper.ge(range.field(),range.value());
                }else {
                    queryWrapper.gt(range.field(),range.value());
                }
            }
            if(range.type() == FieldRange.BoundType.MAX) {
                if(range.includeBound()) {
                    queryWrapper.le(range.field(),range.value());
                }else {
                    queryWrapper.lt(range.field(), range.value());
                }
            }
        }

        Page<PO> page = new Page<>(pagedQuery.getCurrent(), pagedQuery.getSize());
        var pagedResult = mapper.selectPage(page, queryWrapper);
        return new PagedResult<>(
                pagedResult.getRecords().stream().map(PO::toDO).toList(),
                pagedResult.getTotal(),
                pagedResult.getSize(),
                pagedResult.getCurrent()
        );
    }

    @Override
    public List<DO> all() {
        var pos = mapper.selectList(useQueryWrapper());
        return pos.stream().map(PO::toDO).toList();
    }

    @Override
    public long total() {
        return mapper.selectCount(useQueryWrapper());
    }

    @Override
    public long filterTotal(Map<String, Object> filters) {
        QueryWrapper<PO> queryWrapper = useQueryWrapper();
        queryWrapper.allEq(filters);
        return mapper.selectCount(queryWrapper);
    }

    @Override
    public boolean existById(ID id) {
        return mapper.exists(useQueryWrapper().eq("id", id));
    }

    @Override
    public boolean allExistByIds(Set<ID> ids) {
        return mapper.exists(useQueryWrapper().in("id", ids));
    }


    @Override
    @SuppressWarnings("unchecked")
    public Map<ID, Boolean> existByIds(Set<ID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<ID, Boolean> result = new LinkedHashMap<>();
        Set<ID> queryIds = new LinkedHashSet<>();
        for (ID id : ids) {
            result.put(id, false);
            if (id != null) {
                queryIds.add(id);
            }
        }

        if (queryIds.isEmpty()) {
            return result;
        }

        QueryWrapper<PO> queryWrapper = useQueryWrapper().select("id").in("id", queryIds);
        Set<ID> existingIds = mapper.selectObjs(queryWrapper).stream()
                .map(id -> (ID) id)
                .collect(Collectors.toSet());
        existingIds.forEach(id -> result.put(id, true));
        return result;
    }

    @Override
    public boolean existByFilter(Map<String, Object> filters) {
        QueryWrapper<PO> queryWrapper = useQueryWrapper();
        queryWrapper.allEq(filters);
        return mapper.exists(queryWrapper);
    }

    protected QueryWrapper<PO> useQueryWrapper() {
        if(softDeleteMode()){
            return new SoftDeleteQueryWrapper<>();
        }else {
            return new QueryWrapper<>();
        }
    }

    protected boolean checkBatchResult (List<BatchResult> batchResults) {
        for (BatchResult br : batchResults) {
            int[] updateCounts = br.getUpdateCounts();
            for (int count : updateCounts) {
                if (count != 1) { // 假设每条插入影响1行
                    // 如果某条记录插入影响行数不为1，则视为失败，抛异常回滚
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected String sortBy() {
        return "create_time";
    }
}
