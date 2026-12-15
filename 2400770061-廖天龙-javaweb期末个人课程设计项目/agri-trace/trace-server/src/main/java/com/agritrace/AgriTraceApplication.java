package com.agritrace;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 农产品质量安全溯源平台 启动类
 */
@SpringBootApplication
@MapperScan("com.agritrace.mapper")
public class AgriTraceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgriTraceApplication.class, args);
    }
}
