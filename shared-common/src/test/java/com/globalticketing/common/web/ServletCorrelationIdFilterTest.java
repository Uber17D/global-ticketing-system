package com.globalticketing.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;

import com.globalticketing.common.CorrelationConstants;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ServletCorrelationIdFilterTest {

    @Test
    void setsCorrelationIdOnRequestResponseAndMdc() throws ServletException, IOException {
        ServletCorrelationIdFilter filter = new ServletCorrelationIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader(CorrelationConstants.CORRELATION_ID_HEADER, "request-123");

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            assertThat(servletRequest.getAttribute(CorrelationConstants.CORRELATION_ID_ATTRIBUTE))
                    .isEqualTo("request-123");
            assertThat(MDC.get(CorrelationConstants.CORRELATION_ID_MDC_KEY)).isEqualTo("request-123");
        });

        assertThat(response.getHeader(CorrelationConstants.CORRELATION_ID_HEADER)).isEqualTo("request-123");
        assertThat(MDC.get(CorrelationConstants.CORRELATION_ID_MDC_KEY)).isNull();
    }
}
