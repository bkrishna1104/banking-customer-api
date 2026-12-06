package com.techvantage.banking.customer.data;

import static org.assertj.core.api.Assertions.assertThat;

import com.techvantage.banking.customer.model.Customer;
import com.techvantage.banking.customer.model.KycRecord;
import com.techvantage.banking.customer.model.KycStatus;
import org.junit.jupiter.api.Test;

class SyntheticDataGeneratorTest {

    private static final long SEED = 20240601L;

    @Test
    void customerIdsAreZeroPaddedAndSequential() {
        assertThat(SyntheticDataGenerator.customerId(1)).isEqualTo("CUST000001");
        assertThat(SyntheticDataGenerator.customerId(1000)).isEqualTo("CUST001000");
    }

    @Test
    void generationIsDeterministicForTheSameSeed() {
        Customer a = SyntheticDataGenerator.customer(SEED, 42);
        Customer b = SyntheticDataGenerator.customer(SEED, 42);
        assertThat(a.getFirstName()).isEqualTo(b.getFirstName());
        assertThat(a.getLastName()).isEqualTo(b.getLastName());
        assertThat(a.getEmail()).isEqualTo(b.getEmail());
        assertThat(a.getDateOfBirth()).isEqualTo(b.getDateOfBirth());
    }

    @Test
    void contactDetailsAreClearlyFictional() {
        for (int i = 1; i <= 200; i++) {
            Customer c = SyntheticDataGenerator.customer(SEED, i);
            assertThat(c.getEmail()).endsWith("@example.com");
            assertThat(c.getPhone()).startsWith("+00 00000");
        }
    }

    @Test
    void kycRecordBelongsToMatchingCustomerAndHasConsistentDates() {
        for (int i = 1; i <= 500; i++) {
            KycRecord k = SyntheticDataGenerator.kyc(SEED, i);
            assertThat(k.getCustomerId()).isEqualTo(SyntheticDataGenerator.customerId(i));
            assertThat(k.getDocumentNumberMasked()).startsWith("XXXX");
            if (k.getStatus() == KycStatus.VERIFIED || k.getStatus() == KycStatus.EXPIRED) {
                assertThat(k.getVerifiedOn()).isBefore(k.getExpiresOn());
            } else {
                assertThat(k.getVerifiedOn()).isNull();
            }
        }
    }
}
