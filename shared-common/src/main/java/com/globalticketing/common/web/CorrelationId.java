package com.globalticketing.common.web;

import java.util.UUID;
import java.util.regex.Pattern;

import com.globalticketing.common.CorrelationConstants;
import org.slf4j.MDC;

public final class CorrelationId {

    private static final Pattern CORRELATION_ID_PATTERN = Pattern.compile("^[A-Za-z0-9._:-]{1,128}$");

    private CorrelationId() {
    }

    public static String generate() {
        return UUID.randomUUID().toString();
    }

    public static String resolve(String incomingCorrelationId) {
        if (incomingCorrelationId == null) {
            return generate();
        }
        String normalized = incomingCorrelationId.trim();
        if (!CORRELATION_ID_PATTERN.matcher(normalized).matches()) {
            return generate();
        }
        return normalized;
    }

    public static String currentOrNew() {
        String current = MDC.get(CorrelationConstants.CORRELATION_ID_MDC_KEY);
        return current == null || current.isBlank() ? generate() : current;
    }
}
