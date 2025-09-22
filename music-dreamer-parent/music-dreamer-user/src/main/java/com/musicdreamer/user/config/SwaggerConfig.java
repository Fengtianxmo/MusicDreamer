package com.musicdreamer.user.config;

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
 * 用于生成API文档
 */
@Configuration
@EnableOpenApi
public class SwaggerConfig {

    /**
     * 创建API文档的Docket对象
     * @return Docket对象
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .select()
                // 指定扫描的包路径
                .apis(RequestHandlerSelectors.basePackage("com.musicdreamer.user.controller"))
                // 指定路径规则
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 创建API文档的基本信息
     * @return ApiInfo对象
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                // 标题
                .title("Music Dreamer - 用户登录模块API")
                // 描述
                .description("Music Dreamer 悦享音乐平台 - 用户登录模块API文档")
                // 版本
                .version("1.0.0")
                // 作者信息
                .contact(new Contact("Music Dreamer Team", "https://www.musicdreamer.com", "contact@musicdreamer.com"))
                // 许可证
                .license("Apache 2.0")
                // 许可证URL
                .licenseUrl("http://www.apache.org/licenses/LICENSE-2.0.html")
                .build();
    }
}