package com.globalticketing.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class CorrelationIdTest {

    @Test
    void keepsValidIncomingCorrelationId() {
        assertThat(CorrelationId.resolve("client-request-1")).isEqualTo("client-request-1");
    }

    @Test
    void replacesInvalidIncomingCorrelationId() {
        String resolved = CorrelationId.resolve("invalid id with spaces");

        assertThatCodeIsUuid(resolved);
    }

    private static void assertThatCodeIsUuid(String value) {
        assertThat(UUID.fromString(value)).isNotNull();
    }
}
