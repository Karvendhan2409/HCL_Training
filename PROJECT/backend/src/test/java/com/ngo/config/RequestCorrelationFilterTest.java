package com.ngo.config;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestCorrelationFilterTest {

    private final RequestCorrelationFilter filter = new RequestCorrelationFilter();

    @Test
    void preservesSafeRequestIdInResponseAndMdcOnlyForRequest() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(RequestCorrelationFilter.REQUEST_ID_HEADER, "trace-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> loggedRequestId = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> loggedRequestId.set(MDC.get("requestId")));

        assertEquals("trace-123", response.getHeader(RequestCorrelationFilter.REQUEST_ID_HEADER));
        assertEquals("trace-123", loggedRequestId.get());
        assertNull(MDC.get("requestId"));
    }

    @Test
    void replacesUnsafeRequestIdWithGeneratedUuid() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(RequestCorrelationFilter.REQUEST_ID_HEADER, "bad\r\nforged-log-entry");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
        });

        String requestId = response.getHeader(RequestCorrelationFilter.REQUEST_ID_HEADER);
        assertEquals(requestId, request.getAttribute(RequestCorrelationFilter.REQUEST_ID_ATTRIBUTE));
        assertTrue(isUuid(requestId));
    }

    private boolean isUuid(String value) {
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
