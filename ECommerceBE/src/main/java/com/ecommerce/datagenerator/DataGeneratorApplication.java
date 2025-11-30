package com.ecommerce.datagenerator;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 电商造数平台启动类
 */
@SpringBootApplication
@MapperScan("com.ecommerce.datagenerator.mapper")
public class DataGeneratorApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DataGeneratorApplication.class, args);
        System.out.println("=================================");
        System.out.println("电商造数平台启动成功！");
        System.out.println("API地址: http://localhost:8080/api/generator");
        System.out.println("=================================");
    }
}

