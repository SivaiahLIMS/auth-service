package com.sivaiah.auth.service.impl;

import com.sivaiah.auth.dto.CreateUserRequest;
import com.sivaiah.auth.entity.Tenant;
import com.sivaiah.auth.entity.User;
import com.sivaiah.auth.entity.UserRole;
import com.sivaiah.auth.exception.UserNotFoundException;
import com.sivaiah.auth.repository.*;
import com.sivaiah.auth.utils.TraceContext;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Scope;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class UserServiceImpl {
    private final UserRepository userRepo;
    private final TenantRepository tenantRepo;
    private final BranchRepository branchRepo;
    private final RoleRepository roleRepo;
    private final UserRoleRepository userRoleRepo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public List<User> getByTenant(UUID tenantId) {
        Span span = TraceContext.startSpan("user.listByTenant");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.id", tenantId.toString());
            List<User> users = userRepo.findByTenantIdAndActiveTrue(tenantId);
            span.setAttribute("result.count", users.size());
            span.setStatus(StatusCode.OK);
            return users;
        } finally { span.end(); }
    }

    @Transactional(readOnly = true)
    public User getById(UUID id) {
        Span span = TraceContext.startSpan("user.getById");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("user.id", id.toString());
            User user = userRepo.findById(id).orElseThrow(() -> new UserNotFoundException(id.toString()));
            span.setStatus(StatusCode.OK);
            return user;
        } finally { span.end(); }
    }

    @Transactional
    public User create(UUID tenantId, CreateUserRequest req, String createdBy) {
        Span span = TraceContext.startSpan("user.create");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.id",     tenantId.toString());
            span.setAttribute("user.username", req.getUsername());
            span.setAttribute("created.by",    createdBy);

            Tenant tenant = tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found"));
            if (userRepo.existsByEmailAndTenantId(req.getEmail(), tenantId))
                throw new IllegalArgumentException("Email already exists");
            if (userRepo.existsByUsernameAndTenantId(req.getUsername(), tenantId))
                throw new IllegalArgumentException("Username already exists");

            User user = User.builder()
                    .username(req.getUsername()).email(req.getEmail())
                    .passwordHash(encoder.encode(req.getPassword()))
                    .firstName(req.getFirstName()).lastName(req.getLastName()).phone(req.getPhone())
                    .tenant(tenant).active(true).build();

            if (req.getBranchId() != null) branchRepo.findById(req.getBranchId()).ifPresent(user::setBranch);
            User saved = userRepo.save(user);

            if (req.getRoleIds() != null) {
                req.getRoleIds().forEach(roleId -> roleRepo.findById(roleId).ifPresent(role ->
                        userRoleRepo.save(UserRole.builder().user(saved).role(role).assignedBy(createdBy).build())));
            }
            span.setAttribute("user.id", saved.getId().toString());
            span.setStatus(StatusCode.OK);
            return saved;
        } finally { span.end(); }
    }

    @Transactional
    public void deactivate(UUID id) {
        Span span = TraceContext.startSpan("user.deactivate");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("user.id", id.toString());
            User u = getById(id);
            u.setActive(false);
            userRepo.save(u);
            span.setStatus(StatusCode.OK);
        } finally { span.end(); }
    }

    @Transactional
    public void assignRole(UUID userId, UUID roleId, String by) {
        Span span = TraceContext.startSpan("user.assignRole");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("user.id", userId.toString());
            span.setAttribute("role.id", roleId.toString());
            if (userRoleRepo.findByUserIdAndRoleId(userId, roleId).isEmpty()) {
                userRoleRepo.save(UserRole.builder().user(getById(userId))
                        .role(roleRepo.findById(roleId).orElseThrow(() -> new RuntimeException("Role not found")))
                        .assignedBy(by).build());
            }
            span.setStatus(StatusCode.OK);
        } finally { span.end(); }
    }

    @Transactional
    public void removeRole(UUID userId, UUID roleId) {
        Span span = TraceContext.startSpan("user.removeRole");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("user.id", userId.toString());
            span.setAttribute("role.id", roleId.toString());
            userRoleRepo.deleteByUserIdAndRoleId(userId, roleId);
            span.setStatus(StatusCode.OK);
        } finally { span.end(); }
    }
}
