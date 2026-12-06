package com.techvantage.banking.customer.data;

import com.techvantage.banking.customer.config.BankingProperties;
import com.techvantage.banking.customer.model.Customer;
import com.techvantage.banking.customer.model.KycRecord;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds the in-memory H2 database at start-up.
 *
 * <p>Runs before the application reports readiness (Spring publishes ReadinessState.ACCEPTING_TRAFFIC only
 * after all ApplicationRunners finish), so Kubernetes will not route traffic to a Pod with an empty database.
 * JDBC batch inserts are used because JPA saveAll() with assigned IDs issues a SELECT per row.</p>
 *
 * <p>IMPORTANT: H2 in-memory data is lost on every Pod restart and is NOT shared between replicas.
 * Registrations made through the API therefore disappear on restart. This is a training compromise only.</p>
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);
    private static final int BATCH_SIZE = 500;

    private final JdbcTemplate jdbc;
    private final BankingProperties properties;

    public DataInitializer(JdbcTemplate jdbc, BankingProperties properties) {
        this.jdbc = jdbc;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        BankingProperties.Data data = properties.data();
        if (!data.enabled()) {
            LOG.info("Synthetic data initialisation disabled (banking.data.enabled=false)");
            return;
        }
        Integer existing = jdbc.queryForObject("select count(*) from customers", Integer.class);
        if (existing != null && existing > 0) {
            LOG.info("Customers table already populated ({} rows) - skipping seed", existing);
            return;
        }
        long start = System.currentTimeMillis();
        List<Customer> customerBatch = new ArrayList<>(BATCH_SIZE);
        List<KycRecord> kycBatch = new ArrayList<>(BATCH_SIZE);
        for (int i = 1; i <= data.customers(); i++) {
            customerBatch.add(SyntheticDataGenerator.customer(data.seed(), i));
            kycBatch.add(SyntheticDataGenerator.kyc(data.seed(), i));
            if (customerBatch.size() == BATCH_SIZE || i == data.customers()) {
                insertCustomers(customerBatch);
                insertKyc(kycBatch);
                customerBatch.clear();
                kycBatch.clear();
            }
        }
        LOG.info("Seeded {} synthetic customers and KYC records in {} ms",
                data.customers(), System.currentTimeMillis() - start);
    }

    private void insertCustomers(List<Customer> batch) {
        jdbc.batchUpdate("""
                insert into customers (customer_id, first_name, last_name, email, phone, date_of_birth,
                                       city, country, segment, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, batch, batch.size(), (ps, c) -> {
                    ps.setString(1, c.getCustomerId());
                    ps.setString(2, c.getFirstName());
                    ps.setString(3, c.getLastName());
                    ps.setString(4, c.getEmail());
                    ps.setString(5, c.getPhone());
                    ps.setDate(6, Date.valueOf(c.getDateOfBirth()));
                    ps.setString(7, c.getCity());
                    ps.setString(8, c.getCountry());
                    ps.setString(9, c.getSegment().name());
                    ps.setTimestamp(10, Timestamp.from(c.getCreatedAt()));
                    ps.setTimestamp(11, Timestamp.from(c.getUpdatedAt()));
                });
    }

    private void insertKyc(List<KycRecord> batch) {
        jdbc.batchUpdate("""
                insert into kyc_records (kyc_id, customer_id, status, document_type, document_number_masked,
                                         risk_rating, verified_on, expires_on, reviewer)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, batch, batch.size(), (ps, k) -> {
                    ps.setString(1, k.getKycId());
                    ps.setString(2, k.getCustomerId());
                    ps.setString(3, k.getStatus().name());
                    ps.setString(4, k.getDocumentType());
                    ps.setString(5, k.getDocumentNumberMasked());
                    ps.setString(6, k.getRiskRating().name());
                    ps.setDate(7, k.getVerifiedOn() == null ? null : Date.valueOf(k.getVerifiedOn()));
                    ps.setDate(8, k.getExpiresOn() == null ? null : Date.valueOf(k.getExpiresOn()));
                    ps.setString(9, k.getReviewer());
                });
    }
}
