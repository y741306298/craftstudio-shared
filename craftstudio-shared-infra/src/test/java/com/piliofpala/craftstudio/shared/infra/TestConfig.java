package com.piliofpala.craftstudio.shared.infra;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication()
@MapperScan("com.piliofpala.craftstudio.shared.infra.db")
public class TestConfig {
}
