package com.techvantage.banking.customer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI metadata shown at /swagger-ui.html and /v3/api-docs. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customerApiOpenApi() {
        return new OpenAPI().info(new Info()
                .title("TechVantageSolutions Banking - Customer API")
                .version("v1")
                .description("Customer profiles and KYC status for the Internal Banking Operations Portal. "
                        + "TRAINING SYSTEM - all data is synthetic.")
                .license(new License().name("Training use only")));
    }
}
