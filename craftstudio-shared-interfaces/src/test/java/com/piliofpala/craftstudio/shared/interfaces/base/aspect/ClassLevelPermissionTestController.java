package com.piliofpala.craftstudio.shared.interfaces.base.aspect;

import com.piliofpala.craftstudio.shared.interfaces.base.annotation.RequirePermission;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.resp.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 类级权限注解测试控制器：类上声明 permtest:read:allow 作为默认权限。
 * /inherited 继承类级注解；/override 用方法级 permtest:write:allow 覆盖类级。
 */
@RestController
@RequestMapping("/perm-test-class")
@RequirePermission("admin:order:read")
public class ClassLevelPermissionTestController {

    @GetMapping("/inherited")
    public ApiResponse<?> inherited() {
        return ApiResponse.success("ok");
    }

    @GetMapping("/override")
    @RequirePermission("admin:org:write")
    public ApiResponse<?> override() {
        return ApiResponse.success("ok");
    }
}
