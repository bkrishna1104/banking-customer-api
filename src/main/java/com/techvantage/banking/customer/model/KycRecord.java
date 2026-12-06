package com.techvantage.banking.customer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Fictional Know-Your-Customer verification record (one per customer). Document numbers are masked. */
@Entity
@Table(name = "kyc_records")
public class KycRecord {

    @Id
    @Column(name = "kyc_id", length = 12)
    private String kycId;

    @Column(name = "customer_id", nullable = false, unique = true, length = 12)
    private String customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private KycStatus status;

    @Column(name = "document_type", length = 30)
    private String documentType;

    @Column(name = "document_number_masked", length = 20)
    private String documentNumberMasked;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_rating", length = 10)
    private RiskRating riskRating;

    @Column(name = "verified_on")
    private LocalDate verifiedOn;

    @Column(name = "expires_on")
    private LocalDate expiresOn;

    @Column(name = "reviewer", length = 40)
    private String reviewer;

    public KycRecord() {
        // JPA
    }

    public String getKycId() { return kycId; }
    public void setKycId(String kycId) { this.kycId = kycId; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public KycStatus getStatus() { return status; }
    public void setStatus(KycStatus status) { this.status = status; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getDocumentNumberMasked() { return documentNumberMasked; }
    public void setDocumentNumberMasked(String documentNumberMasked) { this.documentNumberMasked = documentNumberMasked; }
    public RiskRating getRiskRating() { return riskRating; }
    public void setRiskRating(RiskRating riskRating) { this.riskRating = riskRating; }
    public LocalDate getVerifiedOn() { return verifiedOn; }
    public void setVerifiedOn(LocalDate verifiedOn) { this.verifiedOn = verifiedOn; }
    public LocalDate getExpiresOn() { return expiresOn; }
    public void setExpiresOn(LocalDate expiresOn) { this.expiresOn = expiresOn; }
    public String getReviewer() { return reviewer; }
    public void setReviewer(String reviewer) { this.reviewer = reviewer; }
}
