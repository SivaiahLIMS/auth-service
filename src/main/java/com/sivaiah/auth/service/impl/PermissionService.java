package com.sivaiah.auth.service.impl;

import com.sivaiah.auth.entity.Permission;
import com.sivaiah.auth.repository.PermissionRepository;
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
public class PermissionService {

    private final PermissionRepository repo;

    @Transactional(readOnly = true)
    public List<Permission> getAll() {
        Span span = TraceContext.startSpan("permission.listAll");
        try (Scope ignored = span.makeCurrent()) {
            List<Permission> perms = repo.findAll();
            span.setAttribute("result.count", perms.size());
            span.setStatus(StatusCode.OK);
            return perms;
        } finally { span.end(); }
    }

    @Transactional(readOnly = true)
    public List<Permission> getByRole(UUID roleId) {
        Span span = TraceContext.startSpan("permission.listByRole");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("role.id", roleId.toString());
            List<Permission> perms = repo.findByRoleId(roleId);
            span.setAttribute("result.count", perms.size());
            span.setStatus(StatusCode.OK);
            return perms;
        } finally { span.end(); }
    }

    @Transactional
    public Permission create(String resource, String action, String description) {
        Span span = TraceContext.startSpan("permission.create");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("permission.resource", resource);
            span.setAttribute("permission.action",   action);
            Permission perm = repo.findByResourceAndAction(resource, action)
                    .orElseGet(() -> repo.save(
                            Permission.builder().resource(resource).action(action).description(description).build()));
            span.setAttribute("permission.id", perm.getId().toString());
            span.setStatus(StatusCode.OK);
            return perm;
        } finally { span.end(); }
    }
}
