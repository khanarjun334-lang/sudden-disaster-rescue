package com.niit.qgj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.niit.qgj.mapper")
public class SDRApplication {
    public static void main(String[] args) {
        SpringApplication.run(SDRApplication.class, args);
    }
}