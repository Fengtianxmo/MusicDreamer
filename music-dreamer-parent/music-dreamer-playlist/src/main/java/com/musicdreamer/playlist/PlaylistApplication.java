package com.musicdreamer.playlist;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 播放列表模块微服务启动类
 * 配置微服务基本信息和组件
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan("com.musicdreamer.playlist.mapper")
@ComponentScan({
        "com.musicdreamer.playlist",
        "com.musicdreamer.common.config",
        "com.musicdreamer.common.utils"
})
public class PlaylistApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlaylistApplication.class, args);
    }
}