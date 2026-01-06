package com.company.procurepulse.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_no", nullable = false, unique = true, length = 30)
    private String invoiceNo;

    // ID-only fields (NO associations)
    @Column(name = "vendor_id", nullable = false)
    private Long vendorId;

    @Column(name = "dept_id", nullable = false)
    private Long deptId;

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    // DRAFT / SUBMITTED / APPROVED / REJECTED / PARTIALLY_PAID / PAID / CANCELLED / OVERDUE
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "submitted_on")
    private LocalDateTime submittedOn;

    @Column(name = "approved_on")
    private LocalDateTime approvedOn;

    @Column(name = "reject_reason", length = 255)
    private String rejectReason;

    // Optimistic locking
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // ===== Constructors =====

    public Invoice() {
        // Required by Hibernate
    }

    public Invoice(String invoiceNo, Long vendorId, Long deptId, Long createdBy,
                   BigDecimal amount, BigDecimal taxAmount,
                   LocalDate invoiceDate, LocalDate dueDate) {

        this.invoiceNo = invoiceNo;
        this.vendorId = vendorId;
        this.deptId = deptId;
        this.createdBy = createdBy;
        this.amount = amount;
        this.taxAmount = taxAmount;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.status = "DRAFT";
    }

    // ===== Getters & Setters =====

    public Long getId() {
        return id;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public Long getVendorId() {
        return vendorId;
    }

    public void setVendorId(Long vendorId) {
        this.vendorId = vendorId;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getSubmittedOn() {
        return submittedOn;
    }

    public void setSubmittedOn(LocalDateTime submittedOn) {
        this.submittedOn = submittedOn;
    }

    public LocalDateTime getApprovedOn() {
        return approvedOn;
    }

    public void setApprovedOn(LocalDateTime approvedOn) {
        this.approvedOn = approvedOn;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public String toString() {
        return "Invoice [id=" + id +
                ", invoiceNo=" + invoiceNo +
                ", vendorId=" + vendorId +
                ", deptId=" + deptId +
                ", status=" + status +
                ", amount=" + amount +
                ", taxAmount=" + taxAmount + "]";
    }
}