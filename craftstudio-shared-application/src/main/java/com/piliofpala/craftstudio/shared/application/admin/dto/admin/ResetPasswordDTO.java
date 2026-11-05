package com.piliofpala.craftstudio.shared.application.admin.dto.admin;

import lombok.Data;

/**
 * 重置密码接口,密码后端生成,后端重置成功返回生成的密码
 */
@Data
public class ResetPasswordDTO {
    private String id;
}
