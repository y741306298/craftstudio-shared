package com.piliofpala.craftstudio.shared.domain.product.base.entity;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.domain.graphics.vo.Size3D;

public class ProductSpec<ID> extends BaseEntity<ID> {
    private String code;
    private String name;
    private String cover;
    private Size3D size3D;
    private String productId;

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

    public Size3D getSize3D() {
        return size3D;
    }

    public void setSize3D(Size3D size3D) {
        this.size3D = size3D;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }
}