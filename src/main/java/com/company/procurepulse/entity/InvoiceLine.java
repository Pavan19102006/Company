package com.company.procurepulse.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "invoice_lines")
public class InvoiceLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID-only reference to Invoice
    @Column(name = "invoice_id", nullable = false)
    private Long invoiceId;

    @Column(name = "item_name", nullable = false, length = 160)
    private String itemName;

    @Column(name = "qty", nullable = false)
    private int qty;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    // ===== Constructors =====

    public InvoiceLine() {
        // Required by Hibernate
    }

    public InvoiceLine(Long invoiceId, String itemName, int qty, BigDecimal unitPrice) {
        this.invoiceId = invoiceId;
        this.itemName = itemName;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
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

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
        recalcLineTotal();
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        recalcLineTotal();
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    // ===== Helper =====
    private void recalcLineTotal() {
        this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
    }

    @Override
    public String toString() {
        return "InvoiceLine [id=" + id +
                ", invoiceId=" + invoiceId +
                ", itemName=" + itemName +
                ", qty=" + qty +
                ", lineTotal=" + lineTotal + "]";
    }
}