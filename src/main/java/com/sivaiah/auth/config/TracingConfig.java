//package com.sivaiah.auth.config;
//
//import com.google.cloud.opentelemetry.trace.TraceExporter;
//import io.opentelemetry.api.OpenTelemetry;
//import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
//import io.opentelemetry.context.propagation.ContextPropagators;
//import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
//import io.opentelemetry.exporter.zipkin.ZipkinSpanExporter;
//import io.opentelemetry.sdk.OpenTelemetrySdk;
//import io.opentelemetry.sdk.resources.Resource;
//import io.opentelemetry.sdk.trace.SdkTracerProvider;
//import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
//import io.opentelemetry.sdk.trace.export.SpanExporter;
//import io.opentelemetry.sdk.trace.samplers.Sampler;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.List;
//
//@Configuration
//@Slf4j
//public class TracingConfig {
//
//    @Value("${spring.application.name:auth-service}")
//    private String appName;
//
//    @Value("${tracing.zipkin.enabled:true}")
//    private boolean zipkinEnabled;
//
//    @Value("${tracing.zipkin.endpoint:http://localhost:9411/api/v2/spans}")
//    private String zipkinEndpoint;
//
//    @Value("${tracing.jaeger.enabled:true}")
//    private boolean jaegerEnabled;
//
//    @Value("${tracing.jaeger.endpoint:http://localhost:4317}")
//    private String jaegerEndpoint;
//
//    @Value("${tracing.gcp.enabled:false}")
//    private boolean gcpEnabled;
//
//    @Value("${tracing.gcp.project-id:}")
//    private String gcpProjectId;
//
//    @Bean
//    @Primary
//    public OpenTelemetry openTelemetry() {
//        Resource resource = Resource.getDefault().toBuilder()
//                .put("service.name", appName)
//                .put("service.version", "1.0.0")
//                .put("deployment.environment", "production")
//                .build();
//
//        List<SpanExporter> exporters = new ArrayList<>();
//
//        if (zipkinEnabled) {
//            try {
//                exporters.add(ZipkinSpanExporter.builder().setEndpoint(zipkinEndpoint).build());
//                log.info("Zipkin exporter configured: {}", zipkinEndpoint);
//            } catch (Exception e) {
//                log.warn("Failed to configure Zipkin exporter: {}", e.getMessage());
//            }
//        }
//
//        if (jaegerEnabled) {
//            try {
//                exporters.add(OtlpGrpcSpanExporter.builder().setEndpoint(jaegerEndpoint).build());
//                log.info("Jaeger OTLP exporter configured: {}", jaegerEndpoint);
//            } catch (Exception e) {
//                log.warn("Failed to configure Jaeger OTLP exporter: {}", e.getMessage());
//            }
//        }
//
//        if (gcpEnabled && gcpProjectId != null && !gcpProjectId.isBlank()) {
//            try {
//                exporters.add(TraceExporter.createWithDefaultConfiguration());
//                log.info("GCP Cloud Trace exporter configured for project: {}", gcpProjectId);
//            } catch (Exception e) {
//                log.warn("Failed to configure GCP Cloud Trace exporter: {}", e.getMessage());
//            }
//        }
//
//        SdkTracerProvider.Builder tracerBuilder = SdkTracerProvider.builder()
//                .setResource(resource)
//                .setSampler(Sampler.alwaysOn());
//
//        for (SpanExporter exporter : exporters) {
//            tracerBuilder.addSpanProcessor(BatchSpanProcessor.builder(exporter).build());
//        }
//
//        return OpenTelemetrySdk.builder()
//                .setTracerProvider(tracerBuilder.build())
//                .setPropagators(ContextPropagators.create(W3CTraceContextPropagator.getInstance()))
//                .buildAndRegisterGlobal();
//    }
//}
