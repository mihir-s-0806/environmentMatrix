package com.amex.identityops.environmentmatrix.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class EnvironmentMatrixSwaggerUiConfig implements WebMvcConfigurer {
    @Value("${ENV_MATRIX_DOMAIN}")
    private String serverUrl;

    @Bean
    public OpenAPI myCustomConfig() {

        return new OpenAPI()
                .info(
                        new Info().title("Environment Matrix API")
                                .description("API documentation for Environment Matrix Service")
                                .version("1.0"))
                .tags(List.of(new Tag().name("Healthcheck API"),
                        new Tag().name("Environment Matrix API")))
                .servers(List.of(new Server().url(serverUrl).description("Live server")));
    }
}

