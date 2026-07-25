package com.example.demoreport;

import com.example.demoreport.config.ReportProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ReportProperties.class)
public class DemoReportApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoReportApplication.class, args);
    }
}
