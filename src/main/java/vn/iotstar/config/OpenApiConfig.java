package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Category & Product RESTful API")
                        .version("1.0.0")
                        .description("Bài tập Lập trình Web (WEBPR330479) - CRUD API trên Spring Boot 3")
                        .contact(new Contact()
                                .name("Huỳnh Viết Chung - MSSV: 24110009")));
    }
}
