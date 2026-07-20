package com.globalticketing.payment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    OpenAPI paymentServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Global Ticketing Payment Service API")
                        .description("Payment simulation, payment event publication, and payment ledger APIs.")
                        .version("0.1.0"));
    }
}
