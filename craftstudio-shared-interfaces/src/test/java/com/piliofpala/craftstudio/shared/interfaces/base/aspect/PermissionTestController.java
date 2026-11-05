package com.piliofpala.craftstudio.shared.interfaces.base.aspect;

import com.piliofpala.craftstudio.shared.interfaces.base.annotation.Logical;
import com.piliofpala.craftstudio.shared.interfaces.base.annotation.RequirePermission;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.resp.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 方法级权限注解测试控制器。
 * 使用测试专用权限码 permtest:read:allow / permtest:write:allow,与 permission.txt 隔离
 */
@RestController
@RequestMapping("/perm-test")
public class PermissionTestController {

    @GetMapping("/public")
    public ApiResponse<?> publicEndpoint() {
        return ApiResponse.success("ok");
    }

    @GetMapping("/read")
    @RequirePermission("admin:order:read")
    public ApiResponse<?> readEndpoint() {
        return ApiResponse.success("ok");
    }

    @GetMapping("/write")
    @RequirePermission("admin:org:write")
    public ApiResponse<?> writeEndpoint() {
        return ApiResponse.success("ok");
    }

    /**
     * OR 语义：持有 permtest:read:allow 或 permtest:write:allow 任一即放行。
     */
    @GetMapping("/read-or-write")
    @RequirePermission(value = {"admin:order:read", "admin:org:write"}, logical = Logical.OR)
    public ApiResponse<?> readOrWriteEndpoint() {
        return ApiResponse.success("ok");
    }

    /**
     * AND 语义：必须同时持有 permtest:read:allow 和 permtest:write:allow 才放行。
     */
    @GetMapping("/read-and-write")
    @RequirePermission(value = {"admin:order:read", "admin:org:write"}, logical = Logical.AND)
    public ApiResponse<?> readAndWriteEndpoint() {
        return ApiResponse.success("ok");
    }
}
