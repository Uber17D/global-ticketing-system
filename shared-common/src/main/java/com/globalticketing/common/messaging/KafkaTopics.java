package com.globalticketing.common.messaging;

import java.util.List;

public final class KafkaTopics {

    public static final String BOOKING_REQUESTED = "booking-requested";
    public static final String BOOKING_CONFIRMED = "booking-confirmed";
    public static final String BOOKING_CANCELLED = "booking-cancelled";
    public static final String PAYMENT_SUCCESS = "payment-success";
    public static final String PAYMENT_FAILED = "payment-failed";

    private static final List<String> ALL_TOPICS = List.of(
            BOOKING_REQUESTED,
            BOOKING_CONFIRMED,
            BOOKING_CANCELLED,
            PAYMENT_SUCCESS,
            PAYMENT_FAILED
    );

    private KafkaTopics() {
    }

    public static List<String> all() {
        return ALL_TOPICS;
    }

    public static boolean isManagedTopic(String topic) {
        return ALL_TOPICS.contains(topic);
    }
}
