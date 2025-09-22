package com.musicdreamer.collection;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 音乐收藏模块微服务启动类
 * 配置微服务基本信息和组件
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan("com.musicdreamer.collection.mapper")
@ComponentScan({
        "com.musicdreamer.collection",
        "com.musicdreamer.common.config",
        "com.musicdreamer.common.utils"
})
public class CollectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(CollectionApplication.class, args);
    }
}