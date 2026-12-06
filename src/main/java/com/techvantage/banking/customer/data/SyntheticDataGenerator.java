package com.techvantage.banking.customer.data;

import com.techvantage.banking.customer.model.Customer;
import com.techvantage.banking.customer.model.CustomerSegment;
import com.techvantage.banking.customer.model.KycRecord;
import com.techvantage.banking.customer.model.KycStatus;
import com.techvantage.banking.customer.model.RiskRating;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Random;

/**
 * Deterministic generator of FICTIONAL customer and KYC data.
 *
 * <p>Determinism matters: the Account and Transaction APIs generate their own data independently but use the
 * same ID formulas, so customer CUST000042 always owns the same accounts in every service. Names are random
 * combinations of common first/last names; e-mails use the reserved example.com domain; phone numbers use a
 * fictional 00000 block. No real person or customer is represented.</p>
 */
public final class SyntheticDataGenerator {

    private static final String[] FIRST_NAMES = {
        "Aarav", "Priya", "Rahul", "Ananya", "Vikram", "Meera", "Arjun", "Kavya", "Rohan", "Isha",
        "James", "Olivia", "Liam", "Emma", "Noah", "Sophia", "Ethan", "Mia", "Lucas", "Amelia",
        "Wei", "Mei", "Hiro", "Yuki", "Omar", "Layla", "Carlos", "Lucia", "Kwame", "Amara"
    };
    private static final String[] LAST_NAMES = {
        "Sharma", "Iyer", "Patel", "Reddy", "Nair", "Gupta", "Menon", "Rao", "Das", "Kapoor",
        "Smith", "Johnson", "Brown", "Taylor", "Wilson", "Clarke", "Walker", "Hall", "Young", "King",
        "Chen", "Tanaka", "Haddad", "Garcia", "Mensah", "Okafor", "Silva", "Novak", "Fischer", "Rossi"
    };
    private static final String[][] CITIES = {
        {"Mumbai", "India"}, {"Bengaluru", "India"}, {"Chennai", "India"}, {"Hyderabad", "India"},
        {"London", "United Kingdom"}, {"Manchester", "United Kingdom"}, {"Singapore", "Singapore"},
        {"Dubai", "United Arab Emirates"}, {"New York", "United States"}, {"Toronto", "Canada"},
        {"Sydney", "Australia"}, {"Frankfurt", "Germany"}
    };
    private static final String[] DOCUMENT_TYPES = {"PASSPORT", "NATIONAL_ID", "DRIVING_LICENCE"};
    private static final Instant BASE_TIME = Instant.parse("2024-01-01T00:00:00Z");
    private static final LocalDate BASE_DATE = LocalDate.of(2024, 1, 1);

    private SyntheticDataGenerator() {
    }

    /** CUST000001 style identifier (1-based sequence). */
    public static String customerId(int sequence) {
        return "CUST%06d".formatted(sequence);
    }

    public static String kycId(int sequence) {
        return "KYC%06d".formatted(sequence);
    }

    /** Per-record RNG so record N is identical regardless of dataset size. */
    private static Random rng(long seed, int sequence, int salt) {
        return new Random(seed * 31 + sequence * 1_000_003L + salt);
    }

    public static Customer customer(long seed, int sequence) {
        Random r = rng(seed, sequence, 1);
        String first = FIRST_NAMES[r.nextInt(FIRST_NAMES.length)];
        String last = LAST_NAMES[r.nextInt(LAST_NAMES.length)];
        String[] city = CITIES[r.nextInt(CITIES.length)];

        Customer c = new Customer();
        c.setCustomerId(customerId(sequence));
        c.setFirstName(first);
        c.setLastName(last);
        c.setEmail("%s.%s.%d@example.com".formatted(first, last, sequence).toLowerCase());
        c.setPhone("+00 00000 %05d".formatted(sequence % 100_000));
        c.setDateOfBirth(LocalDate.of(1950 + r.nextInt(55), 1 + r.nextInt(12), 1 + r.nextInt(28)));
        c.setCity(city[0]);
        c.setCountry(city[1]);
        int segmentRoll = r.nextInt(100);
        c.setSegment(segmentRoll < 70 ? CustomerSegment.RETAIL
                : segmentRoll < 90 ? CustomerSegment.PREMIUM : CustomerSegment.SME);
        Instant created = BASE_TIME.plusSeconds(r.nextInt(365 * 24 * 3600));
        c.setCreatedAt(created);
        c.setUpdatedAt(created);
        return c;
    }

    public static KycRecord kyc(long seed, int sequence) {
        Random r = rng(seed, sequence, 2);
        int statusRoll = r.nextInt(100);
        KycStatus status = statusRoll < 75 ? KycStatus.VERIFIED
                : statusRoll < 88 ? KycStatus.PENDING
                : statusRoll < 95 ? KycStatus.EXPIRED : KycStatus.REJECTED;
        int riskRoll = r.nextInt(100);

        KycRecord k = new KycRecord();
        k.setKycId(kycId(sequence));
        k.setCustomerId(customerId(sequence));
        k.setStatus(status);
        k.setDocumentType(DOCUMENT_TYPES[r.nextInt(DOCUMENT_TYPES.length)]);
        k.setDocumentNumberMasked("XXXX%04d".formatted(r.nextInt(10_000)));
        k.setRiskRating(riskRoll < 70 ? RiskRating.LOW : riskRoll < 93 ? RiskRating.MEDIUM : RiskRating.HIGH);
        if (status == KycStatus.VERIFIED) {
            LocalDate verified = BASE_DATE.minusDays(r.nextInt(1500));
            k.setVerifiedOn(verified);
            k.setExpiresOn(verified.plusYears(5));
        } else if (status == KycStatus.EXPIRED) {
            LocalDate expired = BASE_DATE.minusDays(1 + r.nextInt(90));
            k.setExpiresOn(expired);
            k.setVerifiedOn(expired.minusYears(5));
        }
        k.setReviewer("analyst-%02d".formatted(1 + r.nextInt(25)));
        return k;
    }
}
