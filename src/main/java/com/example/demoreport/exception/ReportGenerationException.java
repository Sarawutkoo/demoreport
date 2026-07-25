package com.example.demoreport.exception;

/** Thrown when a report template cannot be loaded, filled or exported. */
public class ReportGenerationException extends RuntimeException {

    public ReportGenerationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ReportGenerationException(String message) {
        super(message);
    }
}
