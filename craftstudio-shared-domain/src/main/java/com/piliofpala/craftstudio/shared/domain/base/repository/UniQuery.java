package com.piliofpala.craftstudio.shared.domain.base.repository;

import java.util.*;

public class UniQuery {
    private Map<String, Object> eqFilters = new HashMap<>();
    private Map<String, String> likeFilters = new HashMap<>();
    private Map<String, Set<Object>> inFilters = new HashMap<>();
    private List<FieldRange> fieldRanges = new ArrayList<>();

    public UniQuery eq(String field, Object value){
        eqFilters.put(field, value);
        return this;
    }

    public UniQuery like(String field, String value){
        likeFilters.put(field, value);
        return this;
    }

    public UniQuery in(String field, Set<Object> value){
        inFilters.put(field, value);
        return this;
    }

    public UniQuery gt(String field, Object value){
        fieldRanges.add(new FieldRange(field, value, FieldRange.BoundType.MIN, false));
        return this;
    }

    public UniQuery gte(String field, Object value){
        fieldRanges.add(new FieldRange(field, value, FieldRange.BoundType.MIN, true));
        return this;
    }

    public UniQuery lt(String field, Object value){
        fieldRanges.add(new FieldRange(field, value, FieldRange.BoundType.MAX, false));
        return this;
    }

    public UniQuery lte(String field, Object value){
        fieldRanges.add(new FieldRange(field, value, FieldRange.BoundType.MAX, true));
        return this;
    }

    public Map<String, Object> getEqFilters() {
        return eqFilters;
    }

    public Map<String, String> getLikeFilters() {
        return likeFilters;
    }

    public Map<String, Set<Object>> getInFilters() {
        return inFilters;
    }

    public List<FieldRange> getFieldRanges() {
        return fieldRanges;
    }
}
