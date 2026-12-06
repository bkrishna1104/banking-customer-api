package com.techvantage.banking.customer.dto;

import com.techvantage.banking.customer.model.Customer;
import com.techvantage.banking.customer.model.CustomerSegment;
import com.techvantage.banking.customer.model.KycRecord;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;

/** Request/response contracts. Entities are never exposed directly over HTTP. */
public final class CustomerDtos {

    private CustomerDtos() {
    }

    public record CustomerResponse(String customerId, String firstName, String lastName, String fullName,
                                   String email, String phone, LocalDate dateOfBirth, String city,
                                   String country, CustomerSegment segment, Instant createdAt, Instant updatedAt) {

        public static CustomerResponse from(Customer c) {
            return new CustomerResponse(c.getCustomerId(), c.getFirstName(), c.getLastName(),
                    c.getFirstName() + " " + c.getLastName(), c.getEmail(), c.getPhone(), c.getDateOfBirth(),
                    c.getCity(), c.getCountry(), c.getSegment(), c.getCreatedAt(), c.getUpdatedAt());
        }
    }

    public record CreateCustomerRequest(
            @NotBlank @Size(max = 60) String firstName,
            @NotBlank @Size(max = 60) String lastName,
            @NotBlank @Email @Size(max = 120) String email,
            @Pattern(regexp = "^[+0-9 -]{6,30}$", message = "phone must contain digits, spaces, + or -") String phone,
            @NotNull @Past LocalDate dateOfBirth,
            @NotBlank @Size(max = 60) String city,
            @NotBlank @Size(max = 60) String country,
            CustomerSegment segment) {
    }

    /** All fields optional: only non-null values are applied. */
    public record UpdateCustomerRequest(
            @Email @Size(max = 120) String email,
            @Pattern(regexp = "^[+0-9 -]{6,30}$", message = "phone must contain digits, spaces, + or -") String phone,
            @Size(min = 1, max = 60) String city,
            @Size(min = 1, max = 60) String country,
            CustomerSegment segment) {
    }

    public record KycResponse(String kycId, String customerId, String status, String documentType,
                              String documentNumberMasked, String riskRating, LocalDate verifiedOn,
                              LocalDate expiresOn, String reviewer) {

        public static KycResponse from(KycRecord k) {
            return new KycResponse(k.getKycId(), k.getCustomerId(), k.getStatus().name(), k.getDocumentType(),
                    k.getDocumentNumberMasked(), k.getRiskRating().name(), k.getVerifiedOn(), k.getExpiresOn(),
                    k.getReviewer());
        }
    }

    /** Stable paging envelope (Spring's PageImpl JSON shape is not a guaranteed contract). */
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

        public static <T> PageResponse<T> from(Page<T> page) {
            return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                    page.getTotalElements(), page.getTotalPages());
        }
    }

    public record ServiceInfo(String service, String version, String environment, String buildNumber,
                              String gitCommit, Map<String, Long> dataset, String notice) {
    }
}
