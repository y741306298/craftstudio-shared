package com.piliofpala.craftstudio.shared.domain.base.repository;

public record FieldRange(String field, Object value, BoundType type, boolean includeBound) {
    public enum BoundType{
        MIN, MAX
    }
}
