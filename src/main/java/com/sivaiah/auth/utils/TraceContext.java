package com.sivaiah.auth.utils;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import org.slf4j.MDC;

public final class TraceContext {

    private static final String MDC_TRACE_ID = "traceId";
    private static final String MDC_SPAN_ID  = "spanId";

    private TraceContext() {}

    public static Tracer tracer() {
        return GlobalOpenTelemetry.getTracer("com.sivaiah.lims.auth-service", "1.0.0");
    }

    public static Span startSpan(String operationName) {
        Span span = tracer().spanBuilder(operationName)
                .setParent(Context.current())
                .startSpan();
        bindToMdc(span);
        return span;
    }

    public static void bindToMdc(Span span) {
        SpanContext ctx = span.getSpanContext();
        if (ctx.isValid()) {
            MDC.put(MDC_TRACE_ID, ctx.getTraceId());
            MDC.put(MDC_SPAN_ID,  ctx.getSpanId());
        }
    }

    public static void clearMdc() {
        MDC.remove(MDC_TRACE_ID);
        MDC.remove(MDC_SPAN_ID);
    }

    public static String currentTraceId() {
        return Span.current().getSpanContext().getTraceId();
    }

    public static String currentSpanId() {
        return Span.current().getSpanContext().getSpanId();
    }
}
