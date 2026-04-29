package com.artist.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.artist.platform.mapper")
public class CommissionPlatformApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CommissionPlatformApplication.class, args);
    }
}
