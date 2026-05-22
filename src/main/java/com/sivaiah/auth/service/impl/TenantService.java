package com.sivaiah.auth.service.impl;

import com.sivaiah.auth.dto.CreateTenantRequest;
import com.sivaiah.auth.entity.Tenant;
import com.sivaiah.auth.exception.TenantNotFoundException;
import com.sivaiah.auth.repository.TenantRepository;
import com.sivaiah.auth.utils.TraceContext;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Scope;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class TenantService {

    private final TenantRepository repo;

    @Transactional(readOnly = true)
    public List<Tenant> getAll() {
        Span span = TraceContext.startSpan("tenant.listAll");
        try (Scope ignored = span.makeCurrent()) {
            List<Tenant> tenants = repo.findAll();
            span.setAttribute("result.count", tenants.size());
            span.setStatus(StatusCode.OK);
            return tenants;
        } finally { span.end(); }
    }

    @Transactional(readOnly = true)
    public Tenant getById(UUID id) {
        Span span = TraceContext.startSpan("tenant.getById");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.id", id.toString());
            Tenant t = repo.findById(id).orElseThrow(() -> new TenantNotFoundException(id.toString()));
            span.setStatus(StatusCode.OK);
            return t;
        } finally { span.end(); }
    }

    @Transactional
    public Tenant create(CreateTenantRequest req) {
        Span span = TraceContext.startSpan("tenant.create");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.code", req.getCode());
            if (repo.existsByCode(req.getCode()))
                throw new IllegalArgumentException("Tenant code exists: " + req.getCode());
            Tenant saved = repo.save(Tenant.builder()
                    .code(req.getCode()).name(req.getName())
                    .domain(req.getDomain()).maxUsers(req.getMaxUsers()).active(true).build());
            span.setAttribute("tenant.id", saved.getId().toString());
            span.setStatus(StatusCode.OK);
            return saved;
        } finally { span.end(); }
    }

    @Transactional
    public Tenant toggleActive(UUID id) {
        Span span = TraceContext.startSpan("tenant.toggleActive");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.id", id.toString());
            Tenant t = getById(id);
            t.setActive(!t.isActive());
            Tenant saved = repo.save(t);
            span.setAttribute("tenant.active", saved.isActive());
            span.setStatus(StatusCode.OK);
            return saved;
        } finally { span.end(); }
    }
}
