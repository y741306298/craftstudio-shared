package com.piliofpala.craftstudio.shared.domain.base.repository;

public class PagedQuery {
    private long current;
    private int size;

    public PagedQuery() {
    }

    public PagedQuery(long current, int size) {
        this.current = current;
        this.size = size;
    }

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
