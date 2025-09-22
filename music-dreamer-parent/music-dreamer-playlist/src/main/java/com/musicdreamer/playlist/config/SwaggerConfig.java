package com.musicdreamer.playlist.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.oas.annotations.EnableOpenApi;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Swagger配置类
 * 生成API文档以方便前后端开发人员了解API结构和用法
 */
@Configuration
@EnableOpenApi
public class SwaggerConfig {

    /**
     * 创建API文档
     * @return Docket对象
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.musicdreamer.playlist.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * API文档基本信息
     * @return ApiInfo对象
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("Music Dreamer - 播放列表服务API")
                .description("提供播放列表创建、查询、更新、删除等功能的API文档")
                .version("1.0.0")
                .contact(new Contact("Music Dreamer Team", "https://www.musicdreamer.com", "support@musicdreamer.com"))
                .build();
    }
}