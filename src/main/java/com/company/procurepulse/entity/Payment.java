package com.company.procurepulse.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID-only reference to Invoice
    @Column(name = "invoice_id", nullable = false)
    private Long invoiceId;

    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount;

    @Column(name = "paid_on", nullable = false)
    private LocalDateTime paidOn;

    // CASH / UPI / NEFT / RTGS / CARD
    @Column(name = "mode", nullable = false, length = 30)
    private String mode;

    @Column(name = "reference_no", length = 60)
    private String referenceNo;

    // ===== Constructors =====

    public Payment() {
        // Required by Hibernate
    }

    public Payment(Long invoiceId, BigDecimal paidAmount,
                   String mode, String referenceNo) {
        this.invoiceId = invoiceId;
        this.paidAmount = paidAmount;
        this.mode = mode;
        this.referenceNo = referenceNo;
        this.paidOn = LocalDateTime.now();
    }

    // ===== Getters & Setters =====

    public Long getId() {
        return id;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public LocalDateTime getPaidOn() {
        return paidOn;
    }

    public void setPaidOn(LocalDateTime paidOn) {
        this.paidOn = paidOn;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    public void setReferenceNo(String referenceNo) {
        this.referenceNo = referenceNo;
    }

    @Override
    public String toString() {
        return "Payment [id=" + id +
                ", invoiceId=" + invoiceId +
                ", paidAmount=" + paidAmount +
                ", mode=" + mode +
                ", paidOn=" + paidOn + "]";
    }
}