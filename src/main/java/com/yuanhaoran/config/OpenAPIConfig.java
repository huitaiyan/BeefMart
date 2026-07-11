package com.yuanhaoran.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("牛肉销售平台API文档")
                        .description("牛肉销售平台后端API接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("牛肉销售平台")
                                .url("http://localhost:8080/api")
                                .email("contact@example.com")));
    }
}
