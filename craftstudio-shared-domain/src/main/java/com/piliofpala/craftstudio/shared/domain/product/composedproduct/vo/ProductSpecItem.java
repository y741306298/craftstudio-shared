package com.piliofpala.craftstudio.shared.domain.product.composedproduct.vo;

import com.piliofpala.craftstudio.shared.domain.product.base.entity.ProductSpec;

public class ProductSpecItem<ID> {
    private String key;
    private ProductSpec<ID> productSpec;
    private int count;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public ProductSpec<ID> getProductSpec() {
        return productSpec;
    }

    public void setProductSpec(ProductSpec<ID> productSpec) {
        this.productSpec = productSpec;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
