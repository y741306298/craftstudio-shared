package com.piliofpala.craftstudio.shared.interfaces.base.dto.req;

public class IdOnlyApiRequest<ID> extends ApiRequest {
    private ID id;

    public ID getId() {
        return id;
    }

    public void setId(ID id) {
        this.id = id;
    }

    @Override
    public RequestValidationResult validate() {
        if(id==null){
            return RequestValidationResult.invalid("id 不能为空");
        }
        return RequestValidationResult.valid();
    }

}
