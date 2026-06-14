package com.example.uav;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;

/**
 * 无人机管理系统 —— 启动入口。
 *
 * {@code @SpringBootApplication} 标记这是一个 Spring Boot 应用，
 * {@code @MapperScan} 告诉 MyBatis 去哪里找 Mapper 接口（数据访问层）。
 */
@SpringBootApplication
@MapperScan("com.example.uav.repository")
public class UavApplication {

    /**
     * 程序入口。SpringApplication.run 负责启动内嵌 Tomcat、初始化 Spring 容器。
     */
    public static void main(String[] args) {
        SpringApplication.run(UavApplication.class, args);
    }
}
