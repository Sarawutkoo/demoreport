package com.example.demoreport.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Payload for the sales summary PDF endpoint. */
public record SalesReportRequest(

        @Size(max = 120)
        String reportTitle,

        @NotBlank
        @Size(max = 40)
        String documentNo,

        @NotBlank
        @Size(max = 200)
        String customerName,

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate issuedDate,

        @NotEmpty
        List<@NotNull @Valid SalesReportItemRequest> items) {

    public static final String DEFAULT_TITLE = "รายงานสรุปยอดขาย / Sales Summary Report";

    public SalesReportRequest {
        if (reportTitle == null || reportTitle.isBlank()) {
            reportTitle = DEFAULT_TITLE;
        }
        if (issuedDate == null) {
            issuedDate = LocalDate.now();
        }
        // Not List.copyOf: a null element must reach validation as a 400, not blow up here.
        items = (items == null) ? List.of() : Collections.unmodifiableList(new ArrayList<>(items));
    }
}
