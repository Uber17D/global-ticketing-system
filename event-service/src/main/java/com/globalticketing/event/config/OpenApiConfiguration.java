package com.globalticketing.event.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    OpenAPI eventServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Global Ticketing Event Service API")
                        .description("Event catalog and seat availability APIs.")
                        .version("0.1.0"));
    }
}
