package com.globalticketing.event.metrics;

import java.util.function.Supplier;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class EventMetrics {

    private final Counter catalogRequests;
    private final Timer availabilityLookupLatency;

    public EventMetrics(MeterRegistry meterRegistry) {
        this.catalogRequests = Counter.builder("event_catalog_requests_total")
                .description("Total number of event catalog list requests")
                .register(meterRegistry);
        this.availabilityLookupLatency = Timer.builder("event_availability_lookup_latency")
                .description("Latency for event availability lookups")
                .publishPercentileHistogram()
                .register(meterRegistry);
    }

    public void incrementCatalogRequests() {
        catalogRequests.increment();
    }

    public <T> T recordAvailabilityLookup(Supplier<T> supplier) {
        return availabilityLookupLatency.record(supplier);
    }
}
