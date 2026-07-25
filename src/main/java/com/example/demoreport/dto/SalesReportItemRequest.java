package com.example.demoreport.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** A single detail line of the sales summary report. */
public record SalesReportItemRequest(

        @NotBlank
        @Size(max = 200)
        String description,

        @NotNull
        @Min(1)
        Integer quantity,

        @NotNull
        @DecimalMin(value = "0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal unitPrice) {
}
