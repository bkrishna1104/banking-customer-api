package com.techvantage.banking.customer.repository;

import com.techvantage.banking.customer.model.KycRecord;
import com.techvantage.banking.customer.model.KycStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KycRecordRepository extends JpaRepository<KycRecord, String> {

    Optional<KycRecord> findByCustomerId(String customerId);

    long countByStatus(KycStatus status);
}
