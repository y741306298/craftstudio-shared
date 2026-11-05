package com.piliofpala.craftstudio.shared.interfaces.base.dto.req;

import java.util.Set;

public class IdsOnlyApiRequest<ID> extends ApiRequest {
    private Set<ID> ids;

    public Set<ID> getIds() {
        return ids;
    }

    public void setIds(Set<ID> ids) {
        this.ids = ids;
    }

    @Override
    public RequestValidationResult validate() {
        if(ids==null || ids.isEmpty()){
            return RequestValidationResult.invalid("ids 不能为空");
        }
        return RequestValidationResult.valid();
    }

}
