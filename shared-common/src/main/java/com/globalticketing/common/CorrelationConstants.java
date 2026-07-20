package com.globalticketing.common;

public final class CorrelationConstants {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_KAFKA_HEADER = "x-correlation-id";
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    public static final String CORRELATION_ID_ATTRIBUTE = "globalTicketingCorrelationId";

    private CorrelationConstants() {
    }

    public static String requireValidCorrelationId(String correlationId) {
        if (correlationId == null || correlationId.isBlank()) {
            throw new IllegalArgumentException("Correlation id must not be blank");
        }
        return correlationId;
    }
}
