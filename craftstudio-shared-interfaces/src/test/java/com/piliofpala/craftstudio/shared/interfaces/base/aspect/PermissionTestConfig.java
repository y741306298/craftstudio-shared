package com.piliofpala.craftstudio.shared.interfaces.base.aspect;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;

/**
 * 权限切面集成测试上下文：扫描整个 shared 包以加载 application/infra 层 bean
 */
@SpringBootApplication(
        scanBasePackages = "com.piliofpala.craftstudio.shared",
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class
)
public class PermissionTestConfig {
}
