package com.piliofpala.craftstudio.shared.interfaces.base.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口级权限校验注解,声明访问当前接口所需的权限码。
 * 权限码格式为 service: resource:action 如 admin:order:read，
 * 多个权限码之间的逻辑关系由 决定：
 *  Logical#OR 持有任一即放行； Logical#AND 需全部持有才放行(默认)
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    String[] value();

    /**
     * 多权限码之间的逻辑关系,默认 Logical.AND
     */
    Logical logical() default Logical.AND;
}
