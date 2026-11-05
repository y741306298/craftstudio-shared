package com.piliofpala.craftstudio.shared.application.admin.dto.admin;

/**
 * 管理员登录入参DTO
 */
public class AdminLoginDTO {
    private String name;
    private String password;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
