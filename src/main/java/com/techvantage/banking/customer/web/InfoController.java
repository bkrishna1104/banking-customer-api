package com.techvantage.banking.customer.web;

import com.techvantage.banking.customer.config.BankingProperties;
import com.techvantage.banking.customer.dto.CustomerDtos.ServiceInfo;
import com.techvantage.banking.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Version and environment metadata displayed by the portal's "Service health" panel. */
@RestController
@Tag(name = "Service info")
public class InfoController {

    private final BankingProperties properties;
    private final CustomerService service;
    private final String version;

    public InfoController(BankingProperties properties, CustomerService service,
                          ObjectProvider<BuildProperties> buildProperties) {
        this.properties = properties;
        this.service = service;
        BuildProperties build = buildProperties.getIfAvailable();
        this.version = build != null ? build.getVersion() : "dev";
    }

    @GetMapping("/api/v1/info")
    @Operation(summary = "Service version, build and dataset information")
    public ServiceInfo info() {
        Map<String, Long> dataset = new LinkedHashMap<>();
        dataset.put("customers", service.countCustomers());
        dataset.put("kycRecords", service.countKyc());
        return new ServiceInfo("customer-api", version, properties.environment(), properties.buildNumber(),
                properties.gitCommit(), dataset,
                "Training system. Synthetic data held in in-memory H2 - lost on restart.");
    }
}
