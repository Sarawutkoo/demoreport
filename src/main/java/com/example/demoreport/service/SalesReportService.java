package com.example.demoreport.service;

import com.example.demoreport.dto.SalesReportItemRequest;
import com.example.demoreport.dto.SalesReportRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Maps the API payload onto the {@code sales_summary} template: computes the line amounts and the
 * grand total, then delegates the rendering to {@link JasperReportService}.
 */
@Service
public class SalesReportService {

    public static final String TEMPLATE_NAME = "sales_summary";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JasperReportService jasperReportService;

    public SalesReportService(JasperReportService jasperReportService) {
        this.jasperReportService = jasperReportService;
    }

    public byte[] generatePdf(SalesReportRequest request) {
        List<SalesReportRow> rows = toRows(request.items());
        BigDecimal grandTotal = rows.stream()
                .map(SalesReportRow::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("REPORT_TITLE", request.reportTitle());
        parameters.put("DOCUMENT_NO", request.documentNo());
        parameters.put("CUSTOMER_NAME", request.customerName());
        parameters.put("ISSUED_DATE", request.issuedDate().format(DATE_FORMAT));
        parameters.put("GRAND_TOTAL", grandTotal);
        parameters.put("GENERATED_AT", LocalDateTime.now().format(TIMESTAMP_FORMAT));

        return jasperReportService.exportToPdf(TEMPLATE_NAME, parameters, rows);
    }

    private List<SalesReportRow> toRows(List<SalesReportItemRequest> items) {
        List<SalesReportRow> rows = new ArrayList<>(items.size());
        int lineNo = 1;
        for (SalesReportItemRequest item : items) {
            BigDecimal amount = item.unitPrice()
                    .multiply(BigDecimal.valueOf(item.quantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            rows.add(new SalesReportRow(
                    lineNo++,
                    item.description(),
                    item.quantity(),
                    item.unitPrice().setScale(2, RoundingMode.HALF_UP),
                    amount));
        }
        return rows;
    }
}
