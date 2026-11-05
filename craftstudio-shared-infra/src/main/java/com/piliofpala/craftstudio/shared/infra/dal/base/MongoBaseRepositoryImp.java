package com.piliofpala.craftstudio.shared.infra.dal.base;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.domain.base.repository.FieldRange;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;

import com.piliofpala.craftstudio.shared.domain.base.repository.UniQuery;
import com.piliofpala.craftstudio.shared.infra.db.mongo.SoftDeleteQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.FindAndReplaceOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Collation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.*;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

public abstract class MongoBaseRepositoryImp<ID, DO extends BaseEntity<ID>, PO extends BasePO<ID, DO>>
        extends BaseRepositoryImp<ID, DO, PO> {

    @Autowired
    protected MongoTemplate mongoTemplate;
    public abstract Class<PO> poClass();

    @Override
    public DO add(DO _do) {
        PO po = mongoTemplate.insert(BasePO.fromDO(_do, poClass()));
        return po.toDO();
    }

    @Override
    public List<DO> batchAdd(List<DO> items) {
        Collection<PO> pos = mongoTemplate.insertAll(
                items.stream().map(item->BasePO.fromDO(item, poClass())).toList()
        );
        return pos.stream().map(PO::toDO).toList();
    }

    @Override
    public void delete(DO _do) {
        PO po = BasePO.fromDO(_do, poClass());
        if(softDeleteMode()) {
            Update update = new Update();
            update.set(SoftDeleteQuery.DELETED_AT, new Date());
            mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(po.getId())), update, poClass());
        }else {
            mongoTemplate.remove(po);
        }

    }

    @Override
    public void batchDeleteByIds(Collection<ID> ids) {
        if(softDeleteMode()) {
            Update update = new Update();
            update.set(SoftDeleteQuery.DELETED_AT, new Date());
            mongoTemplate.updateMulti(new Query(Criteria.where("_id").in(ids)), update, poClass());
        }else {
            mongoTemplate.remove(new Query(Criteria.where("_id").in(ids)), poClass());
        }

    }

    @Override
    public void update(DO _do) {
        if(_do.getId() == null){
            throw BusinessNotAllowException.badParamsException("Can not update a null id document");
        }
        mongoTemplate.save(BasePO.fromDO(_do, poClass()));
    }

    @Override
    public void batchUpdate(List<DO> items) {
        if(items.isEmpty()){
            return;
        }
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, poClass());
        for (DO item : items) {
            Query query = Query.query(Criteria.where("_id").is(item.getId()));
            bulkOps.replaceOne(
                    query, BasePO.fromDO(item, poClass()), FindAndReplaceOptions.options().upsert()
            );
        }
        bulkOps.execute();
    }

    @Override
    public DO findById(ID id) {
        if(id == null){
            return null;
        }
        PO po = mongoTemplate.findOne(useQuery(Criteria.where("_id").is(id)), poClass());
        if(po!=null){
            return po.toDO();
        }
        return null;
    }

    @Override
    public Map<ID, DO> findByIds(Collection<ID> ids) {
        if(ids == null || ids.isEmpty()){
            return new HashMap<>();
        }
        var pos = mongoTemplate.find(useQuery(Criteria.where("_id").in(ids)), poClass());
        Map<ID, DO> map = new HashMap<>();
        pos.forEach(po->{
            map.put(po.getId(), po.toDO());
        });
        return map;
    }

    @Override
    public List<DO> filterList(Map<String, Object> filters) {
        Criteria criteria = filtersToCriteria(filters);
        var pos = mongoTemplate.find(
                useQuery(criteria).with(Sort.by(sort(), sortBy())),
                poClass()
        );
        return pos.stream().map(BasePO::toDO).toList();
    }

    @Override
    public Set<ID> filterListIds(Map<String, Object> filters) {
        Criteria criteria = filtersToCriteria(filters);
        Query query = useQuery(criteria).with(Sort.by(sort(), sortBy()));
        if(collation()!=null){
            query.collation(collation());
        }
        query.fields().include("_id");

        var pos = mongoTemplate.find(query, poClass());
        return pos.stream().map(BasePO::getId).collect(Collectors.toSet());
    }

    @Override
    public PagedResult<DO> pagedList(PagedQuery pagedQuery) {
        Query query =useQuery().with(Sort.by(sort(), sortBy()))
                .limit(pagedQuery.getSize()).skip((pagedQuery.getCurrent()-1)*pagedQuery.getSize());
        if(collation()!=null){
            query.collation(collation());
        }
        var pos = mongoTemplate.find(query, poClass());
        var total = mongoTemplate.count(useQuery(), poClass());
        return new PagedResult<>(
                pos.stream().map(BasePO::toDO).toList(), total, pagedQuery.getSize(), pagedQuery.getCurrent()
        );
    }

    @Override
    public PagedResult<DO> filterPagedList(Map<String, Object> filters, PagedQuery pagedQuery) {
        Criteria criteria = null;
        for(String key:filters.keySet()){
            Object value = filters.get(key);
            if(criteria == null){
                criteria = Criteria.where(key).is(value);
            }else {
                criteria.and(key).is(value);
            }
        }
        if(criteria == null){
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        Query query = useQuery(criteria)
                .with(Sort.by(sort(), sortBy()))
                .limit(pagedQuery.getSize()).skip((pagedQuery.getCurrent()-1)*pagedQuery.getSize());
        if(collation()!=null){
            query.collation(collation());
        }
        var pos = mongoTemplate.find(query, poClass());

        var total = mongoTemplate.count(useQuery(criteria), poClass());
        return new PagedResult<>(pos.stream().map(BasePO::toDO).toList(), total, pagedQuery.getSize(), pagedQuery.getCurrent());
    }

    @Override
    public PagedResult<DO> fuzzyPagedSearch(Map<String, String> searchFilters, PagedQuery pagedQuery) {
        Criteria criteria = null;
        for(String key:searchFilters.keySet()){
            String value = searchFilters.get(key);
            Pattern pattern = Pattern.compile(Pattern.quote(value), Pattern.CASE_INSENSITIVE);
            if(criteria == null){
                criteria = Criteria.where(key).regex(pattern);
            }else {
                criteria.and(key).regex(pattern);
            }
        }
        if(criteria == null){
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        Query query = useQuery(criteria)
                .with(Sort.by(sort(), sortBy()))
                .limit(pagedQuery.getSize()).skip((pagedQuery.getCurrent()-1)*pagedQuery.getSize());
        if(collation()!=null){
            query.collation(collation());
        }
        var pos = mongoTemplate.find(query, poClass());
        var total = mongoTemplate.count(
            useQuery(criteria),
            poClass()
        );
        return new PagedResult<>(
                pos.stream().map(BasePO::toDO).toList(), total, pagedQuery.getSize(), pagedQuery.getCurrent()
        );
    }

    @Override
    public PagedResult<DO> filterAndFuzzySearch(Map<String, Object> filters, Map<String, String> searchFilters, PagedQuery pagedQuery) {
        Criteria criteria = null;
        for(String key:filters.keySet()){
            Object value = filters.get(key);
            if(criteria == null){
                criteria = Criteria.where(key).is(value);
            }else {
                criteria.and(key).is(value);
            }
        }
        for(String key:searchFilters.keySet()){
            String value = searchFilters.get(key);
            Pattern pattern = Pattern.compile(Pattern.quote(value), Pattern.CASE_INSENSITIVE);
            if(criteria == null){
                criteria = Criteria.where(key).regex(pattern);
            }else {
                criteria.and(key).regex(pattern);
            }
        }
        if(criteria == null){
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        Query query = useQuery(criteria)
                .with(Sort.by(sort(), sortBy()))
                .limit(pagedQuery.getSize()).skip((pagedQuery.getCurrent()-1)*pagedQuery.getSize());
        if(collation()!=null){
            query.collation(collation());
        }
        var pos = mongoTemplate.find(query, poClass());
        var total = mongoTemplate.count(
                useQuery(criteria),
                poClass()
        );
        return new PagedResult<>(
                pos.stream().map(BasePO::toDO).toList(), total, pagedQuery.getSize(), pagedQuery.getCurrent()
        );
    }

    @Override
    public PagedResult<DO> uniPagedQuery(UniQuery uniQuery, PagedQuery pagedQuery) {
        Criteria criteria = null;
        //精准相等条件
        for(String key : uniQuery.getEqFilters().keySet()){
            Object value = uniQuery.getEqFilters().get(key);
            if(criteria == null){
                criteria = Criteria.where(key).is(value);
            }else {
                criteria = criteria.and(key).is(value);
            }
        }
        //模糊匹配条件
        for(String key : uniQuery.getLikeFilters().keySet()){
            String value = uniQuery.getLikeFilters().get(key);
            Pattern pattern = Pattern.compile(Pattern.quote(value), Pattern.CASE_INSENSITIVE);
            if(criteria == null){
                criteria = Criteria.where(key).regex(pattern);
            }else {
                criteria = criteria.and(key).regex(pattern);
            }
        }

        //包含条件
        for(String key : uniQuery.getInFilters().keySet()){
            Set<Object> value = uniQuery.getInFilters().get(key);
            if(criteria == null){
                criteria = Criteria.where(key).in(value);
            }else {
                criteria = criteria.and(key).in(value);
            }
        }

        //字段范围条件
        //注意，mongo的大于和小于如果作用在一个字段不能用and连接，而是criteria.and(field).gte().lte()
        var fieldGroup = uniQuery.getFieldRanges().stream().collect(Collectors.groupingBy(FieldRange::field));
        for (List<FieldRange> ranges : fieldGroup.values()) {
            for (int i=0;i<ranges.size();i++) {
                var range = ranges.get(i);
                if(range.type() == FieldRange.BoundType.MIN) {
                    if(criteria == null){
                        criteria = Criteria.where(range.field());
                    }else if(i==0){
                        criteria = criteria.and(range.field());//and 会建立新链，并产生新criteria
                    }
                    if(range.includeBound()) {
                        criteria.gte(range.value());
                    }else {
                        criteria.gt(range.value());
                    }
                }
                if(range.type() == FieldRange.BoundType.MAX) {
                    if(criteria == null){
                        criteria = Criteria.where(range.field());
                    }else if(i==0){
                        criteria = criteria.and(range.field());
                    }
                    if(range.includeBound()) {
                        criteria.lte(range.value());
                    }else {
                        criteria.lt(range.value());
                    }
                }
            }

        }
        if(criteria == null){
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        Query query = useQuery(criteria)
                .with(Sort.by(sort(), sortBy()))
                .limit(pagedQuery.getSize()).skip((pagedQuery.getCurrent()-1)*pagedQuery.getSize());
        if(collation()!=null){
            query.collation(collation());
        }
        var pos = mongoTemplate.find(query, poClass());
        var total = mongoTemplate.count(
                useQuery(criteria),
                poClass()
        );
        return new PagedResult<>(
                pos.stream().map(BasePO::toDO).toList(), total, pagedQuery.getSize(), pagedQuery.getCurrent()
        );
    }

    @Override
    public List<DO> all() {
        var pos = mongoTemplate.find(useQuery(), poClass());
        return pos.stream().map(BasePO::toDO).toList();
    }

    @Override
    public long total() {
        return mongoTemplate.count(useQuery(), poClass());
    }

    @Override
    public long filterTotal(Map<String, Object> filters) {
        Criteria criteria = null;
        for(String key:filters.keySet()){
            Object value = filters.get(key);
            if(criteria == null){
                criteria = Criteria.where(key).is(value);
            }else {
                criteria.and(key).is(value);
            }
        }
        if(criteria == null){
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        return mongoTemplate.count(useQuery(criteria), poClass());
    }

    @Override
    public boolean existById(ID id) {
        return mongoTemplate.exists(useQuery(Criteria.where("_id").is(id)), poClass());
    }

    @Override
    public boolean allExistByIds(Set<ID> ids) {
        long count = mongoTemplate.count(useQuery(Criteria.where("_id").in(ids)), poClass());
        return  count == ids.size();
    }

    @Override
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

        Query query = useQuery(Criteria.where("_id").in(queryIds));
        if(collation()!=null){
            query.collation(collation());
        }
        query.fields().include("_id");

        Set<ID> existingIds = mongoTemplate.find(query, poClass()).stream()
                .map(BasePO::getId)
                .collect(Collectors.toSet());
        existingIds.forEach(id -> result.put(id, true));
        return result;
    }

    protected Query useQuery() {
        if(softDeleteMode()){
            return new SoftDeleteQuery();
        }else {
            return new Query();
        }
    }


    @Override
    public boolean existByFilter(Map<String, Object> filters) {
        Criteria criteria = null;
        for(String key:filters.keySet()){
            Object value = filters.get(key);
            if(criteria == null){
                criteria = Criteria.where(key).is(value);
            }else {
                criteria.and(key).is(value);
            }
        }
        if(criteria == null){
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        return mongoTemplate.exists(useQuery(criteria), poClass());
    }

    protected Query useQuery(Criteria criteria) {
        if(softDeleteMode()){
            return new SoftDeleteQuery(criteria);
        }else {
            return new Query(criteria);
        }
    }

    protected Criteria filtersToCriteria(Map<String, Object> filters) {
        Criteria criteria = null;
        for(String key:filters.keySet()){
            Object value = filters.get(key);
            if(criteria == null){
                criteria = Criteria.where(key).is(value);
            }else {
                criteria.and(key).is(value);
            }
        }
        if(criteria == null){
            throw BusinessNotAllowException.badParamsException("查询条件不能为空！");
        }
        return criteria;
    }

    @Override
    protected String[] sortBy() {
        return new String[]{"_id"};
    }

    protected Sort.Direction sort(){
        return Sort.Direction.DESC;
    }

    protected Collation collation(){
        return null;
    }
}
