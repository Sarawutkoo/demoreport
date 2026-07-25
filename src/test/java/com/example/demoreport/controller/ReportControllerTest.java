package com.example.demoreport.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReportControllerTest {

    private static final String ENDPOINT = "/api/v1/reports/sales-summary/pdf";

    private static final String VALID_PAYLOAD = """
            {
              "reportTitle": "รายงานสรุปยอดขาย",
              "documentNo": "INV-2026-0001",
              "customerName": "บริษัท ทดสอบ จำกัด",
              "issuedDate": "2026-07-25",
              "items": [
                { "description": "ค่าพัฒนาระบบ", "quantity": 2, "unitPrice": 15000.00 },
                { "description": "Annual maintenance", "quantity": 1, "unitPrice": 8500.50 }
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void generatesPdfDocument() throws Exception {
        MvcResult result = mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PAYLOAD))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("attachment")))
                .andReturn();

        byte[] pdf = result.getResponse().getContentAsByteArray();
        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.ISO_8859_1)).isEqualTo("%PDF-");
    }

    @Test
    void servesPdfInlineWhenRequested() throws Exception {
        mockMvc.perform(post(ENDPOINT)
                        .param("inline", "true")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PAYLOAD))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("inline")));
    }

    @Test
    void rejectsPayloadWithoutItems() throws Exception {
        String payload = """
                {
                  "documentNo": "INV-2026-0002",
                  "customerName": "บริษัท ทดสอบ จำกัด",
                  "items": []
                }
                """;

        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.items").exists());
    }

    @Test
    void rejectsItemWithInvalidQuantity() throws Exception {
        String payload = """
                {
                  "documentNo": "INV-2026-0003",
                  "customerName": "ACME Co., Ltd.",
                  "items": [
                    { "description": "Consulting", "quantity": 0, "unitPrice": 100.00 }
                  ]
                }
                """;

        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['items[0].quantity']").exists());
    }
}
