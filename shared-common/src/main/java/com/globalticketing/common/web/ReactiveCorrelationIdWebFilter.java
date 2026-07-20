package com.globalticketing.common.web;

import com.globalticketing.common.CorrelationConstants;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Order(Ordered.HIGHEST_PRECEDENCE)
public final class ReactiveCorrelationIdWebFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = CorrelationId.resolve(
                exchange.getRequest().getHeaders().getFirst(CorrelationConstants.CORRELATION_ID_HEADER)
        );
        exchange.getAttributes().put(CorrelationConstants.CORRELATION_ID_ATTRIBUTE, correlationId);
        exchange.getResponse().getHeaders().set(CorrelationConstants.CORRELATION_ID_HEADER, correlationId);
        return chain.filter(exchange)
                .contextWrite(context -> context.put(CorrelationConstants.CORRELATION_ID_MDC_KEY, correlationId));
    }
}
