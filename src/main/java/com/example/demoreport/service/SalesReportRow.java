package com.example.demoreport.service;

import java.math.BigDecimal;

/**
 * One detail row handed to JasperReports.
 *
 * <p>Kept as a JavaBean on purpose: {@code JRBeanCollectionDataSource} reads fields through
 * getters, so a {@code record} accessor ({@code description()}) would not be visible to
 * {@code $F{description}}.
 */
public class SalesReportRow {

    private final Integer no;
    private final String description;
    private final Integer quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal amount;

    public SalesReportRow(Integer no, String description, Integer quantity, BigDecimal unitPrice, BigDecimal amount) {
        this.no = no;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = amount;
    }

    public Integer getNo() {
        return no;
    }

    public String getDescription() {
        return description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
