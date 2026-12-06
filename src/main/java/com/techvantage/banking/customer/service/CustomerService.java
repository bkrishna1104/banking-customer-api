package com.techvantage.banking.customer.service;

import com.techvantage.banking.customer.data.SyntheticDataGenerator;
import com.techvantage.banking.customer.dto.CustomerDtos.CreateCustomerRequest;
import com.techvantage.banking.customer.dto.CustomerDtos.CustomerResponse;
import com.techvantage.banking.customer.dto.CustomerDtos.KycResponse;
import com.techvantage.banking.customer.dto.CustomerDtos.PageResponse;
import com.techvantage.banking.customer.dto.CustomerDtos.UpdateCustomerRequest;
import com.techvantage.banking.customer.model.Customer;
import com.techvantage.banking.customer.model.CustomerSegment;
import com.techvantage.banking.customer.model.KycRecord;
import com.techvantage.banking.customer.model.KycStatus;
import com.techvantage.banking.customer.model.RiskRating;
import com.techvantage.banking.customer.repository.CustomerRepository;
import com.techvantage.banking.customer.repository.KycRecordRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic for customer enquiries, registration and KYC look-ups. */
@Service
@Transactional(readOnly = true)
public class CustomerService {

    static final int MAX_PAGE_SIZE = 100;

    private final CustomerRepository customers;
    private final KycRecordRepository kycRecords;
    private final Clock clock;

    public CustomerService(CustomerRepository customers, KycRecordRepository kycRecords, Clock clock) {
        this.customers = customers;
        this.kycRecords = kycRecords;
        this.clock = clock;
    }

    public CustomerResponse getCustomer(String customerId) {
        return CustomerResponse.from(findCustomer(customerId));
    }

    public PageResponse<CustomerResponse> search(String query, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), clampSize(size), Sort.by("customerId"));
        String q = query == null ? "" : query.trim();
        var result = q.isEmpty() ? customers.findAll(pageRequest) : customers.search(q, pageRequest);
        return PageResponse.from(result.map(CustomerResponse::from));
    }

    public KycResponse getKyc(String customerId) {
        findCustomer(customerId); // 404 if the customer itself is unknown
        return kycRecords.findByCustomerId(customerId)
                .map(KycResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("No KYC record for customer " + customerId));
    }

    @Transactional
    public CustomerResponse register(CreateCustomerRequest request) {
        String newId = SyntheticDataGenerator.customerId(nextSequence());
        Instant now = Instant.now(clock);

        Customer c = new Customer();
        c.setCustomerId(newId);
        c.setFirstName(request.firstName().trim());
        c.setLastName(request.lastName().trim());
        c.setEmail(request.email().trim().toLowerCase());
        c.setPhone(request.phone());
        c.setDateOfBirth(request.dateOfBirth());
        c.setCity(request.city().trim());
        c.setCountry(request.country().trim());
        c.setSegment(request.segment() == null ? CustomerSegment.RETAIL : request.segment());
        c.setCreatedAt(now);
        c.setUpdatedAt(now);
        customers.save(c);

        // Every newly registered customer starts with a PENDING KYC check.
        KycRecord kyc = new KycRecord();
        kyc.setKycId(newId.replace("CUST", "KYC"));
        kyc.setCustomerId(newId);
        kyc.setStatus(KycStatus.PENDING);
        kyc.setDocumentType("PENDING_SUBMISSION");
        kyc.setDocumentNumberMasked("XXXX0000");
        kyc.setRiskRating(RiskRating.MEDIUM);
        kyc.setReviewer("unassigned");
        kycRecords.save(kyc);

        return CustomerResponse.from(c);
    }

    @Transactional
    public CustomerResponse update(String customerId, UpdateCustomerRequest request) {
        Customer c = findCustomer(customerId);
        if (request.email() != null) {
            c.setEmail(request.email().trim().toLowerCase());
        }
        if (request.phone() != null) {
            c.setPhone(request.phone());
        }
        if (request.city() != null) {
            c.setCity(request.city().trim());
        }
        if (request.country() != null) {
            c.setCountry(request.country().trim());
        }
        if (request.segment() != null) {
            c.setSegment(request.segment());
        }
        c.setUpdatedAt(Instant.now(clock));
        return CustomerResponse.from(customers.save(c));
    }

    public long countCustomers() {
        return customers.count();
    }

    public long countKyc() {
        return kycRecords.count();
    }

    private Customer findCustomer(String customerId) {
        return customers.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer " + customerId + " not found"));
    }

    private int nextSequence() {
        String max = customers.findMaxCustomerId();
        return max == null ? 1 : Integer.parseInt(max.substring(4)) + 1;
    }

    static int clampSize(int size) {
        if (size <= 0) {
            return 20;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
