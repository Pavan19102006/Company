package com.company.procurepulse.dto;

import java.math.BigDecimal;

public class KeyValueDTO {

    private String key;
    private BigDecimal value;

    public KeyValueDTO(String key, BigDecimal value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public BigDecimal getValue() {
        return value;
    }
}