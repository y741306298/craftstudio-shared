package com.piliofpala.craftstudio.shared.interfaces.base.dto.req;


import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;

public class PagedApiRequest extends ApiRequest{
    private int current;
    private int size;

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    @Override
    public RequestValidationResult validate(){
        if(current <= 0) {
            return RequestValidationResult.invalid("当前页(current)必须大于0");
        }
        if(size <= 0 || size > maxPageSize()) {
            return RequestValidationResult.invalid("每页大小(size)必须在1-"+maxPageSize()+"之间");
        }
        return RequestValidationResult.valid();

    }

    public PagedQuery toPagedQuery() {
        return new PagedQuery(current, size);
    }

    protected int maxPageSize() {
        return 100;
    }
}
