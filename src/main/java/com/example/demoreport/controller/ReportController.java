package com.example.demoreport.controller;

import com.example.demoreport.dto.SalesReportRequest;
import com.example.demoreport.service.SalesReportService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final SalesReportService salesReportService;

    public ReportController(SalesReportService salesReportService) {
        this.salesReportService = salesReportService;
    }

    /**
     * Generates the sales summary PDF.
     *
     * @param inline render in the browser instead of triggering a download
     */
    @PostMapping(value = "/sales-summary/pdf",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generateSalesSummary(
            @Valid @RequestBody SalesReportRequest request,
            @RequestParam(defaultValue = "false") boolean inline) {

        byte[] pdf = salesReportService.generatePdf(request);
        String fileName = "sales-summary-" + request.documentNo() + ".pdf";

        ContentDisposition disposition = (inline
                ? ContentDisposition.inline()
                : ContentDisposition.attachment())
                .filename(fileName, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(pdf);
    }
}
