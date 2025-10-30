package com.snowCool.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "application_settings")
public class ApplicationSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String logoUrl;
    private String invoicePrefix;

    // Challan numbering configuration
    private String challanNumberFormat; // e.g., CH-{YYYY}-{SEQ:5}
    private Integer challanSequence;    // next sequence number
    private String challanSequenceResetPolicy; // NONE, YEAR, MONTH, DAY
    private java.time.LocalDate sequenceLastResetDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (challanSequence == null) challanSequence = 1;
        if (challanSequenceResetPolicy == null) challanSequenceResetPolicy = "NONE";
        if (sequenceLastResetDate == null) sequenceLastResetDate = java.time.LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public String getInvoicePrefix() { return invoicePrefix; }
    public void setInvoicePrefix(String invoicePrefix) { this.invoicePrefix = invoicePrefix; }

    public String getChallanNumberFormat() { return challanNumberFormat; }
    public void setChallanNumberFormat(String challanNumberFormat) { this.challanNumberFormat = challanNumberFormat; }

    public Integer getChallanSequence() { return challanSequence; }
    public void setChallanSequence(Integer challanSequence) { this.challanSequence = challanSequence; }

    public String getChallanSequenceResetPolicy() { return challanSequenceResetPolicy; }
    public void setChallanSequenceResetPolicy(String challanSequenceResetPolicy) { this.challanSequenceResetPolicy = challanSequenceResetPolicy; }
    public java.time.LocalDate getSequenceLastResetDate() { return sequenceLastResetDate; }
    public void setSequenceLastResetDate(java.time.LocalDate sequenceLastResetDate) { this.sequenceLastResetDate = sequenceLastResetDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
