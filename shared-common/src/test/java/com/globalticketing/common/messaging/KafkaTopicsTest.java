package com.globalticketing.common.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class KafkaTopicsTest {

    @Test
    void exposesAllRequiredTopics() {
        assertThat(KafkaTopics.all())
                .containsExactly(
                        "booking-requested",
                        "booking-confirmed",
                        "booking-cancelled",
                        "payment-success",
                        "payment-failed"
                );
    }

    @Test
    void allTopicsIsImmutable() {
        assertThatThrownBy(() -> KafkaTopics.all().add("other-topic"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
