package com.sivaiah.auth.security;

import com.sivaiah.auth.utils.TraceContext;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.context.Scope;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
@Slf4j
public class TracingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        Span span = TraceContext.tracer()
                .spanBuilder(req.getMethod() + " " + req.getRequestURI())
                .setSpanKind(SpanKind.SERVER)
                .startSpan();

        try (Scope ignored = span.makeCurrent()) {
            TraceContext.bindToMdc(span);
            res.setHeader("X-Trace-Id", span.getSpanContext().getTraceId());
            res.setHeader("X-Span-Id",  span.getSpanContext().getSpanId());

            span.setAttribute("http.method",  req.getMethod());
            span.setAttribute("http.url",     req.getRequestURI());
            span.setAttribute("peer.address", req.getRemoteAddr());

            chain.doFilter(req, res);

            span.setAttribute("http.status_code", res.getStatus());
        } catch (Exception e) {
            span.recordException(e);
            throw e;
        } finally {
            span.end();
            TraceContext.clearMdc();
        }
    }
}
