package com.example.demoreport.service;

import com.example.demoreport.config.ReportProperties;
import com.example.demoreport.exception.ReportGenerationException;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thin wrapper around the JasperReports engine: resolves a template by name, fills it with
 * parameters plus a bean collection, and exports the result as PDF bytes.
 *
 * <p>Templates live on the classpath under {@code app.report.template-location}. A precompiled
 * {@code .jasper} file wins over the {@code .jrxml} source, so a build step can compile templates
 * ahead of time without any code change.
 */
@Service
public class JasperReportService {

    private static final Logger log = LoggerFactory.getLogger(JasperReportService.class);

    private final ReportProperties properties;
    private final Map<String, JasperReport> compiledTemplates = new ConcurrentHashMap<>();

    public JasperReportService(ReportProperties properties) {
        this.properties = properties;
    }

    /**
     * Fills {@code templateName} and exports it to PDF.
     *
     * @param templateName template file name without extension, e.g. {@code sales_summary}
     * @param parameters   report parameters ({@code $P{...}}); may be empty
     * @param data         detail rows exposed as fields ({@code $F{...}}); may be empty
     * @return the generated PDF document
     */
    public byte[] exportToPdf(String templateName, Map<String, Object> parameters, Collection<?> data) {
        long startedAt = System.nanoTime();
        JasperReport template = resolveTemplate(templateName);
        // JasperReports mutates the parameter map, so hand it a copy it may own.
        Map<String, Object> fillParameters = new HashMap<>(parameters);
        JRDataSource dataSource = (data == null || data.isEmpty())
                ? new JREmptyDataSource()
                : new JRBeanCollectionDataSource(data);

        try {
            JasperPrint print = JasperFillManager.fillReport(template, fillParameters, dataSource);
            byte[] pdf = JasperExportManager.exportReportToPdf(print);
            log.debug("Generated '{}' ({} pages, {} bytes) in {} ms",
                    templateName, print.getPages().size(), pdf.length,
                    (System.nanoTime() - startedAt) / 1_000_000);
            return pdf;
        } catch (Exception e) {
            throw new ReportGenerationException("Failed to generate report '" + templateName + "'", e);
        }
    }

    private JasperReport resolveTemplate(String templateName) {
        if (!properties.cacheTemplates()) {
            return loadTemplate(templateName);
        }
        return compiledTemplates.computeIfAbsent(templateName, this::loadTemplate);
    }

    private JasperReport loadTemplate(String templateName) {
        Resource compiled = new ClassPathResource(templatePath(templateName, ".jasper"));
        if (compiled.exists()) {
            try (InputStream in = compiled.getInputStream()) {
                return (JasperReport) JRLoader.loadObject(in);
            } catch (Exception e) {
                throw new ReportGenerationException("Cannot load compiled template '" + templateName + "'", e);
            }
        }

        Resource source = new ClassPathResource(templatePath(templateName, ".jrxml"));
        if (!source.exists()) {
            throw new ReportGenerationException("Report template not found: " + templateName);
        }
        try (InputStream in = source.getInputStream()) {
            log.info("Compiling report template '{}'", templateName);
            return JasperCompileManager.compileReport(in);
        } catch (Exception e) {
            throw new ReportGenerationException("Cannot compile template '" + templateName + "'", e);
        }
    }

    private String templatePath(String templateName, String extension) {
        return properties.templateLocation() + "/" + templateName + extension;
    }
}
