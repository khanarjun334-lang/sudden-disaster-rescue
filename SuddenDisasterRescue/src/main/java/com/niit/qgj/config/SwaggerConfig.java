package com.niit.qgj.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI sdrOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sudden Disaster Rescue API")
                        .description("SuddenDisasterRescue 后端接口（springdoc-openapi）")
                        .version("v1.0")
                        .contact(new Contact().name("SDR Team").email("team@example.com"))
                        .license(new License().name("MIT")))
                .externalDocs(new ExternalDocumentation()
                        .description("项目文档与说明")
                        .url("/Doc"));
    }
}
