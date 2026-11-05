package com.piliofpala.craftstudio.shared.interfaces;


import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;

@SpringBootApplication(
        scanBasePackages = {
                "com.piliofpala.craftstudio.shared.interfaces",
        },
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class
)
public class TestConfig {
}
