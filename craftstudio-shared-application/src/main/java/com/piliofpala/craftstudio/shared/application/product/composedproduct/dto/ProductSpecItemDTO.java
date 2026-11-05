package com.piliofpala.craftstudio.shared.application.product.composedproduct.dto;

import com.piliofpala.craftstudio.shared.application.exception.BadDTOException;
import com.piliofpala.craftstudio.shared.application.product.dto.ProductSpecDTO;
import com.piliofpala.craftstudio.shared.domain.product.composedproduct.vo.ProductSpecItem;


public class ProductSpecItemDTO {
    private ProductSpecDTO productSpec;
    private int count;

    public ProductSpecItem<String> toDO() {
        if(productSpec == null) {
            throw new BadDTOException();
        }
        ProductSpecItem<String> productSpecItem = new ProductSpecItem<>();
        productSpecItem.setCount(count);
        productSpecItem.setProductSpec(productSpec.toDO());
        return productSpecItem;
    }

    public static ProductSpecItemDTO fromDO(ProductSpecItem productSpecItem) {
        ProductSpecItemDTO itemDTO = new ProductSpecItemDTO();
        itemDTO.setCount(productSpecItem.getCount());
        itemDTO.setProductSpec(ProductSpecDTO.fromDO(productSpecItem.getProductSpec()));
        return itemDTO;
    }

    public ProductSpecDTO getProductSpec() {
        return productSpec;
    }

    public void setProductSpec(ProductSpecDTO productSpec) {
        this.productSpec = productSpec;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
