package com.piliofpala.craftstudio.shared.domain.base.entity;

import java.util.Date;
public abstract class BaseEntity<ID> {
    private ID id;
    private Date createTime;
    private Date updateTime;

    public ID getId() {
        return id;
    }

    public void setId(ID id) {
        this.id = id;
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

