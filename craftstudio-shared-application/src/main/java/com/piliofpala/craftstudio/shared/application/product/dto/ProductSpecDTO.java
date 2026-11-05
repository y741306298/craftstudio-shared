package com.piliofpala.craftstudio.shared.application.product.dto;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.piliofpala.craftstudio.shared.application.file.dto.ImageEditDraftDTO;
import com.piliofpala.craftstudio.shared.application.product.composedproduct.dto.ComposedProductSpecDTO;
import com.piliofpala.craftstudio.shared.application.product.composedproduct.dto.ProductSpecItemDTO;
import com.piliofpala.craftstudio.shared.application.product.mtoproduct.dto.MTOProductSpecDTO;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.graphics.vo.Size3D;
import com.piliofpala.craftstudio.shared.domain.product.base.entity.ProductSpec;
import com.piliofpala.craftstudio.shared.domain.product.composedproduct.entity.ComposedProductSpec;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.entity.MTOProductSpec;
import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.MaterialConfig;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class ProductSpecDTO extends HashMap<String, Object> {
    private String id;
    private String code;
    private String name;
    private String cover;
    private Size3D size3D;
    private String productId;
    private Date createTime;
    private Date updateTime;

    public ProductSpec<String> toDO() {
        ProductSpec<String> productSpec = null;
        String jsonStr = JSON.toJSONString(this, JSONWriter.Feature.WriteMapNullValue);
        if(containsKey("processFlow") && containsKey("materialConfig")) {// MTOProductSpec
            productSpec = JSON.parseObject(jsonStr, MTOProductSpecDTO.class).toDO();
        }else if(containsKey("productSpecItems")) {//ComposedProductSpec
            productSpec = JSON.parseObject(jsonStr, ComposedProductSpecDTO.class).toDO();
        }else {//MTSProductSpec
            throw BusinessNotAllowException.badParamsException("暂不支持成品商品传输");
        }

        productSpec.setId(pickValue("id", String.class));
        productSpec.setName(pickValue("name", String.class));
        productSpec.setCode(pickValue("code", String.class));
        productSpec.setCover(pickValue("cover", String.class));
        productSpec.setSize3D(pickValue("size3D", Size3D.class));
        productSpec.setProductId(pickValue("productId", String.class));
        productSpec.setCreateTime(pickValue("createTime", Date.class));
        productSpec.setUpdateTime(pickValue("updateTime", Date.class));
        return productSpec;
    }

    public static ProductSpecDTO fromDO(ProductSpec productSpec) {
        if(productSpec == null){
            return null;
        }
        if(productSpec instanceof ComposedProductSpec composedProductSpec) {
            return ComposedProductSpecDTO.fromDO(composedProductSpec);
        }else if(productSpec instanceof MTOProductSpec mtoProductSpec) {
            return MTOProductSpecDTO.fromDO(mtoProductSpec);
        }
        throw BusinessNotAllowException.badParamsException("暂不支持成品商品传输");
    }

    private <T> T pickValue(String key, Class<T> clazz) {
        if(!containsKey(key)){
            return null;
        }
        Object value = get(key);
        if(value.getClass() != clazz){
            return null;
        }
        return (T) value;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
