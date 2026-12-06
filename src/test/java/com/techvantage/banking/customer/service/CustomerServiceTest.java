package com.techvantage.banking.customer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techvantage.banking.customer.data.SyntheticDataGenerator;
import com.techvantage.banking.customer.dto.CustomerDtos.CreateCustomerRequest;
import com.techvantage.banking.customer.dto.CustomerDtos.UpdateCustomerRequest;
import com.techvantage.banking.customer.model.Customer;
import com.techvantage.banking.customer.model.CustomerSegment;
import com.techvantage.banking.customer.model.KycRecord;
import com.techvantage.banking.customer.model.KycStatus;
import com.techvantage.banking.customer.repository.CustomerRepository;
import com.techvantage.banking.customer.repository.KycRecordRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    private static final Instant NOW = Instant.parse("2025-01-15T10:00:00Z");

    @Mock
    private CustomerRepository customers;
    @Mock
    private KycRecordRepository kycRecords;

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(customers, kycRecords, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void getCustomerThrowsNotFoundForUnknownId() {
        when(customers.findById("CUST999999")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getCustomer("CUST999999"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("CUST999999");
    }

    @Test
    void registerAllocatesNextIdAndCreatesPendingKyc() {
        when(customers.findMaxCustomerId()).thenReturn("CUST001000");
        when(customers.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.register(new CreateCustomerRequest("Test", "User", "Test.User@Example.com",
                "+00 00000 12345", LocalDate.of(1990, 5, 1), "Pune", "India", null));

        assertThat(response.customerId()).isEqualTo("CUST001001");
        assertThat(response.email()).isEqualTo("test.user@example.com");
        assertThat(response.segment()).isEqualTo(CustomerSegment.RETAIL);
        assertThat(response.createdAt()).isEqualTo(NOW);

        ArgumentCaptor<KycRecord> kyc = ArgumentCaptor.forClass(KycRecord.class);
        verify(kycRecords).save(kyc.capture());
        assertThat(kyc.getValue().getStatus()).isEqualTo(KycStatus.PENDING);
        assertThat(kyc.getValue().getCustomerId()).isEqualTo("CUST001001");
    }

    @Test
    void updateAppliesOnlyProvidedFields() {
        Customer existing = SyntheticDataGenerator.customer(1L, 7);
        String originalPhone = existing.getPhone();
        when(customers.findById(existing.getCustomerId())).thenReturn(Optional.of(existing));
        when(customers.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.update(existing.getCustomerId(),
                new UpdateCustomerRequest(null, null, "Kochi", null, CustomerSegment.PREMIUM));

        assertThat(response.city()).isEqualTo("Kochi");
        assertThat(response.segment()).isEqualTo(CustomerSegment.PREMIUM);
        assertThat(response.phone()).isEqualTo(originalPhone);
        assertThat(response.updatedAt()).isEqualTo(NOW);
    }

    @Test
    void pageSizeIsClamped() {
        assertThat(CustomerService.clampSize(0)).isEqualTo(20);
        assertThat(CustomerService.clampSize(5000)).isEqualTo(CustomerService.MAX_PAGE_SIZE);
        assertThat(CustomerService.clampSize(15)).isEqualTo(15);
    }
}
