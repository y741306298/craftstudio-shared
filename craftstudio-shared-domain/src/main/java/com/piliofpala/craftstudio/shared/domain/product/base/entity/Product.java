package com.piliofpala.craftstudio.shared.domain.product.base.entity;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;


public class Product<ID> extends BaseEntity<ID> {
    private String code;
    private String name;
    private String cover;
    private String categoryId;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
}
