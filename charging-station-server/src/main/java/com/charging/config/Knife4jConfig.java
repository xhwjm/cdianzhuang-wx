package com.charging.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("新能源充电站管理平台 API")
                        .version("1.0.0")
                        .description("基于微信小程序的新能源充电站管理平台接口文档")
                        .contact(new Contact()
                                .name("开发者")
                                .email("developer@example.com")));
    }
}
