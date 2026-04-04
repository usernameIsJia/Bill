package com.aiblog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.aiblog.mapper")
public class AiblogApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiblogApplication.class, args);
    }
}
