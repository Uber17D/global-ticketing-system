package com.globalticketing.common.web;

import java.io.IOException;

import com.globalticketing.common.CorrelationConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

@Order(Ordered.HIGHEST_PRECEDENCE)
public final class ServletCorrelationIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String correlationId = CorrelationId.resolve(request.getHeader(CorrelationConstants.CORRELATION_ID_HEADER));
        request.setAttribute(CorrelationConstants.CORRELATION_ID_ATTRIBUTE, correlationId);
        response.setHeader(CorrelationConstants.CORRELATION_ID_HEADER, correlationId);
        MDC.put(CorrelationConstants.CORRELATION_ID_MDC_KEY, correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(CorrelationConstants.CORRELATION_ID_MDC_KEY);
        }
    }
}
