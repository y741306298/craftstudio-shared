package com.piliofpala.craftstudio.shared.application.product.composedproduct.dto;

import com.piliofpala.craftstudio.shared.application.exception.BadDTOException;
import com.piliofpala.craftstudio.shared.application.product.dto.ProductSpecDTO;
import com.piliofpala.craftstudio.shared.domain.product.base.entity.ProductSpec;
import com.piliofpala.craftstudio.shared.domain.product.composedproduct.entity.ComposedProductSpec;

import java.util.ArrayList;
import java.util.List;

public class ComposedProductSpecDTO{
    private List<ProductSpecItemDTO> productSpecItems;

    public List<ProductSpecItemDTO> getProductSpecItems() {
        return productSpecItems;
    }

    public void setProductSpecItems(List<ProductSpecItemDTO> productSpecItems) {
        this.productSpecItems = productSpecItems;
    }

    public ProductSpec<String> toDO() {
        if(productSpecItems == null || productSpecItems.isEmpty()) {
            throw new BadDTOException();
        }
        ComposedProductSpec composedProductSpec = new ComposedProductSpec();
        for(ProductSpecItemDTO productSpecItemDTO : productSpecItems){
            composedProductSpec.addProductSpecItem(productSpecItemDTO.toDO());
        }
        return composedProductSpec;
    }

    public static ProductSpecDTO fromDO(ComposedProductSpec composedProductSpec) {
        if(composedProductSpec.getProductSpecItems() == null || composedProductSpec.getProductSpecItems().isEmpty()) {
            throw new BadDTOException();
        }
        ProductSpecDTO dto = new ProductSpecDTO();
        var productSpecItems = new ArrayList<ProductSpecItemDTO>();
        dto.put("productSpecItems",productSpecItems);
        for(var productSpecItem : composedProductSpec.getProductSpecItems()){
            productSpecItems.add(ProductSpecItemDTO.fromDO(productSpecItem));
        }
        return dto;
    }
}
