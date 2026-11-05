package com.piliofpala.craftstudio.shared.interfaces.base.dto.req;


import java.util.Map;

public class PagedFiltersRequest extends PagedApiRequest{
    private Map<String, String> filters;

    public Map<String, String> getFilters() {
        return filters;
    }

    public void setFilters(Map<String, String> filters) {
        this.filters = filters;
    }

    @Override
    public RequestValidationResult validate() {
        if(filters == null || filters.isEmpty()){
            return RequestValidationResult.invalid("查询条件 filters 不能为空！");
        }
        return super.validate();
    }
}
