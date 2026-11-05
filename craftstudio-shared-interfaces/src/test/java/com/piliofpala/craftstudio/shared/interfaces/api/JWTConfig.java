package com.piliofpala.craftstudio.shared.interfaces.api;

import com.piliofpala.craftstudio.shared.interfaces.base.config.JWTInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class JWTConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry
                .addInterceptor(new JWTInterceptor())
                .excludePathPatterns("/user/token")
                .excludePathPatterns("/user/login/*");
    }
}
