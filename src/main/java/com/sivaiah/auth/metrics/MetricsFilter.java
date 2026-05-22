package com.sivaiah.auth.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(2)
@RequiredArgsConstructor
public class MetricsFilter extends OncePerRequestFilter {

    private final MeterRegistry registry;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        Timer.Sample sample = Timer.start(registry);
        try {
            chain.doFilter(req, res);
        } finally {
            String path = normalizePath(req.getRequestURI());
            String method = req.getMethod();
            String status = String.valueOf(res.getStatus());

            sample.stop(Timer.builder("lims.auth.http.request.duration")
                    .tag("method", method)
                    .tag("path", path)
                    .tag("status", status)
                    .register(registry));

            registry.counter("lims.auth.http.requests.total",
                    "method", method,
                    "path", path,
                    "status", status
            ).increment();
        }
    }

    private String normalizePath(String uri) {
        return uri.replaceAll(
                "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}",
                "{id}"
        );
    }
}
