package com.techvantage.banking.customer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalised configuration (application.yml / environment variables / Helm ConfigMap).
 *
 * @param environment  logical environment name shown in the UI (DEV only in this project)
 * @param buildNumber  CI build (workflow run) number injected at deploy time
 * @param gitCommit    Git commit SHA injected at deploy time
 * @param data         synthetic dataset settings
 */
@ConfigurationProperties(prefix = "banking")
public record BankingProperties(String environment, String buildNumber, String gitCommit, Data data) {

    /**
     * Dataset sizes. Every service must use the SAME customers/accounts/transactions values so that
     * the deterministic ID relationships line up across services.
     */
    public record Data(boolean enabled, int customers, int accounts, int transactions, long seed) {
    }

    public BankingProperties {
        if (environment == null || environment.isBlank()) {
            environment = "DEV";
        }
        if (buildNumber == null || buildNumber.isBlank()) {
            buildNumber = "local";
        }
        if (gitCommit == null || gitCommit.isBlank()) {
            gitCommit = "unknown";
        }
        if (data == null) {
            data = new Data(true, 1000, 2500, 10000, 20240601L);
        }
    }
}
