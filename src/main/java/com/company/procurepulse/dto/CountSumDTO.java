package com.company.procurepulse.dto;

import java.math.BigDecimal;

public class CountSumDTO {

    private String label;
    private Long count;
    private BigDecimal total;

    public CountSumDTO(String label, Long count, BigDecimal total) {
        this.label = label;
        this.count = count;
        this.total = total;
    }

    public String getLabel() {
        return label;
    }

    public Long getCount() {
        return count;
    }

    public BigDecimal getTotal() {
        return total;
    }
}