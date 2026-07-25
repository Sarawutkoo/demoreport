package com.example.demoreport.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for report template loading.
 *
 * @param templateLocation classpath folder that holds the {@code .jrxml} / {@code .jasper} templates
 * @param cacheTemplates   keep compiled templates in memory; turn off while designing a report so
 *                         edits are picked up without a restart
 */
@ConfigurationProperties(prefix = "app.report")
public record ReportProperties(String templateLocation, boolean cacheTemplates) {

    public ReportProperties {
        if (templateLocation == null || templateLocation.isBlank()) {
            templateLocation = "reports";
        }
    }
}
