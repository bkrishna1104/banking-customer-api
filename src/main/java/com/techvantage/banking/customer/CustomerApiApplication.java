package com.techvantage.banking.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * TechVantageSolutions Internal Banking Operations Portal - Customer API.
 *
 * <p>Training application. All data is synthetic and generated at start-up into an
 * in-memory H2 database. Nothing here is a real banking system.</p>
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CustomerApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerApiApplication.class, args);
    }
}
