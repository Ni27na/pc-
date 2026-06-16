package com.bookkeeper;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 生活记账本 - 启动类
 * 
 * @MapperScan 扫描 Mapper 接口所在包，使 MyBatis-Plus 能自动注册
 */
@SpringBootApplication
@MapperScan("com.bookkeeper.mapper")
public class BookKeeperApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookKeeperApplication.class, args);
        System.out.println("========================================");
        System.out.println("   生活记账本后端服务启动成功！");
        System.out.println("   访问地址: http://localhost:8080");
        System.out.println("========================================");
    }
}