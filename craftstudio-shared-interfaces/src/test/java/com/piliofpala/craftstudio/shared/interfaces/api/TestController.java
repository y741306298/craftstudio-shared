package com.piliofpala.craftstudio.shared.interfaces.api;

import com.piliofpala.craftstudio.shared.infra.auth.AuthContext;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.resp.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test")
    public ApiResponse<?> test() {
        System.out.println("test===");
        String name = AuthContext.getAttr("name");
        return ApiResponse.success(name);
    }
}
