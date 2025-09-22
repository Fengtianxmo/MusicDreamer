package com.musicdreamer.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * 用户登录模块微服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient // 启用服务发现
@MapperScan("com.musicdreamer.user.mapper") // 扫描Mapper接口
@ComponentScan({
        "com.musicdreamer.user",
        "com.musicdreamer.common" // 扫描公共模块的组件
})
public class UserApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}