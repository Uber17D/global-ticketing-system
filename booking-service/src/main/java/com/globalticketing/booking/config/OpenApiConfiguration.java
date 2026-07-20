package com.globalticketing.booking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    OpenAPI bookingServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Global Ticketing Booking Service API")
                        .description("Seat locking, booking orchestration, cancellation, and waitlist APIs.")
                        .version("0.1.0"));
    }
}
