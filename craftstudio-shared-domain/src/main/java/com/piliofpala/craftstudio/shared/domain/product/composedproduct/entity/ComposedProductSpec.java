package com.piliofpala.craftstudio.shared.domain.product.composedproduct.entity;

import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.product.base.entity.ProductSpec;
import com.piliofpala.craftstudio.shared.domain.product.composedproduct.vo.ProductSpecItem;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.entity.MTOProductSpec;

import java.util.*;

public class ComposedProductSpec extends ProductSpec<String> {
    private List<ProductSpecItem<String>> productSpecItems;

    public List<ProductSpecItem<String>> getProductSpecItems() {
        return productSpecItems;
    }

    public void addProductSpecItem(ProductSpecItem<String> productSpecItem){
        if(productSpecItems == null) {
            productSpecItems = new ArrayList<>();
        }
        if(productSpecItem.getKey() == null){
            productSpecItem.setKey("item-"+productSpecItems.size());
        }
        productSpecItems.add(productSpecItem);
    }

    @Override
    public String getCover() {
        if(productSpecItems!=null && !productSpecItems.isEmpty()) {
            var productSpec = productSpecItems.getFirst().getProductSpec();
            if(productSpec!=null){
                return productSpec.getCover();
            }
        }
        return super.getCover();
    }

    public MTOProductSpec pickMTOProduct(List<String> specKeyChain) {
        ProductSpec<?> currentProductSpec = this;

        for (String specKey : specKeyChain) {
            if (!(currentProductSpec instanceof ComposedProductSpec composedProductSpec)) {
                throw BusinessNotAllowException.badParamsException("ProductSpec 不是 ComposedProductSpec类型");
            }

            List<ProductSpecItem<String>> productSpecItems = composedProductSpec.getProductSpecItems();
            if (productSpecItems == null || productSpecItems.isEmpty()) {
                throw BusinessNotAllowException.badParamsException("ComposedProductSpec 的 productSpecItems 为空");
            }

            ProductSpecItem<String> productSpecItem = productSpecItems.stream()
                    .filter(item -> Objects.equals(item.getKey(), specKey))
                    .findFirst()
                    .orElseThrow(() -> BusinessNotAllowException.badParamsException("未找到对应的 ProductSpecItem 对象"));

            currentProductSpec = productSpecItem.getProductSpec();
        }

        if (!(currentProductSpec instanceof MTOProductSpec mtoProductSpec)) {
            throw BusinessNotAllowException.badParamsException("specKeyChain 指向的 ProductSpec不是 MTOProductSpec 类型");
        }
        return mtoProductSpec;
    }

    public Set<String> findAllIncludesMaterialIds() {
        if(productSpecItems == null || productSpecItems.isEmpty()){
            return Set.of();
        }
        Set<String> matIds = new HashSet<>();
        for (ProductSpecItem<String> productSpecItem : productSpecItems) {
            if(productSpecItem.getProductSpec() instanceof ComposedProductSpec composedProductSpec) {
                matIds.addAll(composedProductSpec.findAllIncludesMaterialIds());
            }else if(productSpecItem.getProductSpec() instanceof MTOProductSpec mtoProductSpec) {
                matIds.add(mtoProductSpec.getMaterialConfig().getMaterialId());
            }
        }
        return matIds;
    }
}
