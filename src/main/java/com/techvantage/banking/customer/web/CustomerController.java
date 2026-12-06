package com.techvantage.banking.customer.web;

import com.techvantage.banking.customer.dto.CustomerDtos.CreateCustomerRequest;
import com.techvantage.banking.customer.dto.CustomerDtos.CustomerResponse;
import com.techvantage.banking.customer.dto.CustomerDtos.KycResponse;
import com.techvantage.banking.customer.dto.CustomerDtos.PageResponse;
import com.techvantage.banking.customer.dto.CustomerDtos.UpdateCustomerRequest;
import com.techvantage.banking.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customers", description = "Fictional customer profiles and KYC status")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Search customers by ID, name, e-mail or city (empty query lists all)")
    public PageResponse<CustomerResponse> search(@RequestParam(name = "q", required = false) String query,
                                                 @RequestParam(name = "page", defaultValue = "0") int page,
                                                 @RequestParam(name = "size", defaultValue = "20") int size) {
        return service.search(query, page, size);
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Retrieve customer details")
    public CustomerResponse get(@PathVariable("customerId") String customerId) {
        return service.getCustomer(customerId);
    }

    @GetMapping("/{customerId}/kyc")
    @Operation(summary = "Retrieve KYC verification status")
    public KycResponse kyc(@PathVariable("customerId") String customerId) {
        return service.getKyc(customerId);
    }

    @PostMapping
    @Operation(summary = "Register a fictional customer (KYC starts as PENDING)")
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse created = service.register(request);
        return ResponseEntity.created(URI.create("/api/v1/customers/" + created.customerId())).body(created);
    }

    @PutMapping("/{customerId}")
    @Operation(summary = "Update contact details or segment")
    public CustomerResponse update(@PathVariable("customerId") String customerId,
                                   @Valid @RequestBody UpdateCustomerRequest request) {
        return service.update(customerId, request);
    }
}
