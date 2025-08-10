package com.sd;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.sd.mapper")
public class SdSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SdSystemApplication.class, args);
    }
} 