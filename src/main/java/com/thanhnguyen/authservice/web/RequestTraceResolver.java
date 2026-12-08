package com.thanhnguyen.authservice.web;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RequestTraceResolver {

    public static final String HEADER_TRACE_ID = "X-Trace-Id";
    public static final String HEADER_REQUEST_ID = "X-Request-Id";

    public String resolveTraceId(ServerHttpRequest request) {
        if (request != null) {
            String traceId = request.getHeaders().getFirst(HEADER_TRACE_ID);
            if (traceId != null && !traceId.isBlank()) {
                return traceId.trim();
            }
            String requestId = request.getHeaders().getFirst(HEADER_REQUEST_ID);
            if (requestId != null && !requestId.isBlank()) {
                return requestId.trim();
            }
        }
        return UUID.randomUUID().toString();
    }
}