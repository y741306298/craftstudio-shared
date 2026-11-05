package com.piliofpala.craftstudio.shared.interfaces.base.aspect;

import com.piliofpala.craftstudio.shared.application.admin.query.AdminPermissionQueryService;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.exception.UnauthorizedException;
import com.piliofpala.craftstudio.shared.infra.auth.AuthContext;
import com.piliofpala.craftstudio.shared.interfaces.base.annotation.Logical;
import com.piliofpala.craftstudio.shared.interfaces.base.annotation.RequirePermission;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 接口级权限校验切面，拦截标注了RequirePermission的 Controller 方法或类。
 * 校验流程：
 * 方法级 RequirePermission优先, 否则回退到类级声明；均无则直接放行
 * 当方法和类上均有权限时,使用方法上添加的权限
 * 从 AuthContext取当前登录管理员 id.目前暂未使用缓存
 * 调用 AdminPermissionQueryService#getAdminPermissionCodes 获取已持有权限码,按声明逻辑计算缺失权限码
 * 未登录抛 UnauthorizedException 401，
 * 权限不足抛  BusinessNotAllowException（403）,异常消息包含缺失的具体权限码,
 */
@Aspect
@Component
public class RequirePermissionAspect {

    @Autowired
    AdminPermissionQueryService adminPermissionQueryService;

    @Around("@within(com.piliofpala.craftstudio.shared.interfaces.base.annotation.RequirePermission) || "
            + "@annotation(com.piliofpala.craftstudio.shared.interfaces.base.annotation.RequirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        RequirePermission anno = resolveAnnotation(joinPoint);
        if (anno == null) {
            return joinPoint.proceed();
        }

        String uid = AuthContext.getUid();
        if (uid == null) {
            throw new UnauthorizedException("未登录,无权访问该资源");
        }

        List<String> missingPermissions = resolveMissingPermissions(uid, anno);
        if (!missingPermissions.isEmpty()) {
            throw BusinessNotAllowException.forbiddenException(
                    "权限不足,缺少权限:" + String.join(",", missingPermissions));
        }
        return joinPoint.proceed();
    }

    /**
     * 按注解声明的逻辑关系计算缺失的权限码：
     * AND 语义返回所有未持有的声明权限码；OR 语义在任一权限码已持有时返回空集,否则返回全部声明权限码。
     * 返回空列表表示权限校验通过。
     */
    private List<String> resolveMissingPermissions(String uid, RequirePermission anno) {
        String[] requiredCodes = anno.value();
        if (requiredCodes == null || requiredCodes.length == 0) {
            return Collections.emptyList();
        }
        Set<String> ownedCodes = adminPermissionQueryService.getAdminPermissionCodes(uid);
        if (anno.logical() == Logical.AND) {
            return Arrays.stream(requiredCodes)
                    .filter(code -> !ownedCodes.contains(code))
                    .collect(Collectors.toList());
        }
        boolean hasAny = Arrays.stream(requiredCodes).anyMatch(ownedCodes::contains);
        return hasAny ? Collections.emptyList() : Arrays.asList(requiredCodes);
    }

    private RequirePermission resolveAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequirePermission methodAnno = method.getAnnotation(RequirePermission.class);
        if (methodAnno != null) {
            return methodAnno;
        }
        return method.getDeclaringClass().getAnnotation(RequirePermission.class);
    }
}
