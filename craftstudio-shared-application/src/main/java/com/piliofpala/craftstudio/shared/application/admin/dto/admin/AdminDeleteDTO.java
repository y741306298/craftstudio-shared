package com.piliofpala.craftstudio.shared.application.admin.dto.admin;

import java.util.Set;


public class AdminDeleteDTO {
    private Set<String> ids;

    public Set<String> getIds() {
        return ids;
    }

    public void setIds(Set<String> ids) {
        this.ids = ids;
    }
}
