package com.sivaiah.auth.service.impl;

import com.sivaiah.auth.dto.CreateRoleRequest;
import com.sivaiah.auth.entity.Permission;
import com.sivaiah.auth.entity.Role;
import com.sivaiah.auth.entity.RolePermission;
import com.sivaiah.auth.entity.Tenant;
import com.sivaiah.auth.repository.PermissionRepository;
import com.sivaiah.auth.repository.RoleRepository;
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
public class RoleService {

    private final RoleRepository roleRepo;
    private final TenantRepository tenantRepo;
    private final PermissionRepository permRepo;

    @Transactional(readOnly = true)
    public List<Role> getByTenant(UUID tenantId) {
        Span span = TraceContext.startSpan("role.listByTenant");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.id", tenantId.toString());
            List<Role> roles = roleRepo.findByTenantId(tenantId);
            span.setAttribute("result.count", roles.size());
            span.setStatus(StatusCode.OK);
            return roles;
        } finally { span.end(); }
    }

    @Transactional
    public Role create(UUID tenantId, CreateRoleRequest req) {
        Span span = TraceContext.startSpan("role.create");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.id", tenantId.toString());
            span.setAttribute("role.name", req.getName());
            if (roleRepo.existsByNameAndTenantId(req.getName(), tenantId))
                throw new IllegalArgumentException("Role already exists: " + req.getName());
            Tenant tenant = tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found"));
            Role role = Role.builder().name(req.getName()).description(req.getDescription()).tenant(tenant).build();
            if (req.getPermissionIds() != null) {
                req.getPermissionIds().forEach(pid -> permRepo.findById(pid).ifPresent(p ->
                        role.getRolePermissions().add(RolePermission.builder().role(role).permission(p).build())));
            }
            Role saved = roleRepo.save(role);
            span.setAttribute("role.id", saved.getId().toString());
            span.setStatus(StatusCode.OK);
            return saved;
        } finally { span.end(); }
    }

    @Transactional
    public void addPermission(UUID roleId, UUID permId) {
        Span span = TraceContext.startSpan("role.addPermission");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("role.id",       roleId.toString());
            span.setAttribute("permission.id", permId.toString());
            Role role = roleRepo.findById(roleId).orElseThrow(() -> new RuntimeException("Role not found"));
            Permission perm = permRepo.findById(permId).orElseThrow(() -> new RuntimeException("Permission not found"));
            boolean exists = role.getRolePermissions().stream()
                    .anyMatch(rp -> rp.getPermission().getId().equals(permId));
            if (!exists) {
                role.getRolePermissions().add(RolePermission.builder().role(role).permission(perm).build());
                roleRepo.save(role);
            }
            span.setStatus(StatusCode.OK);
        } finally { span.end(); }
    }

    @Transactional
    public void delete(UUID roleId) {
        Span span = TraceContext.startSpan("role.delete");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("role.id", roleId.toString());
            Role role = roleRepo.findById(roleId).orElseThrow(() -> new RuntimeException("Role not found"));
            if (role.isSystemRole()) throw new IllegalStateException("Cannot delete a system role");
            roleRepo.delete(role);
            span.setStatus(StatusCode.OK);
        } finally { span.end(); }
    }
}

