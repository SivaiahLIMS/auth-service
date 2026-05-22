package com.sivaiah.auth.service.impl;

import com.sivaiah.auth.config.JwtConfig;
import com.sivaiah.auth.dto.LoginRequest;
import com.sivaiah.auth.dto.LoginResponse;
import com.sivaiah.auth.entity.Tenant;
import com.sivaiah.auth.entity.User;
import com.sivaiah.auth.exception.TenantNotFoundException;
import com.sivaiah.auth.exception.UnauthorizedException;
import com.sivaiah.auth.repository.PermissionRepository;
import com.sivaiah.auth.repository.TenantRepository;
import com.sivaiah.auth.repository.UserRepository;
import com.sivaiah.auth.repository.UserRoleRepository;
import com.sivaiah.auth.security.CustomUserDetails;
import com.sivaiah.auth.utils.TraceContext;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Scope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service @RequiredArgsConstructor @Slf4j
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;
    private final TenantRepository tenantRepo;
    private final UserRepository userRepo;
    private final UserRoleRepository userRoleRepo;
    private final PermissionRepository permRepo;
    private final AuditService audit;

    @Transactional
    public LoginResponse login(LoginRequest req, String ip, String ua) {
        Span span = TraceContext.startSpan("auth.login");
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("tenant.code",   req.getTenantCode());
            span.setAttribute("auth.username", req.getUsername());
            span.setAttribute("peer.address",  ip);

            Tenant tenant = tenantRepo.findByCode(req.getTenantCode())
                    .orElseThrow(() -> new TenantNotFoundException(req.getTenantCode()));
            if (!tenant.isActive()) throw new UnauthorizedException("Tenant is inactive");

            span.setAttribute("tenant.id", tenant.getId().toString());

            User user = userRepo.findByUsernameAndTenantId(req.getUsername(), tenant.getId())
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

            if (user.isAccountLocked()) {
                audit.recordLogin(user.getId(), user.getUsername(), tenant.getId(), ip, ua, false, "Locked");
                throw new LockedException("Account locked. Try again later.");
            }

            try {
                authManager.authenticate(new UsernamePasswordAuthenticationToken(
                        req.getUsername() + ":" + tenant.getId(), req.getPassword()));
            } catch (BadCredentialsException e) {
                int attempts = user.getFailedAttempts() + 1;
                userRepo.incrementFailedAttempts(user.getId());
                if (attempts >= 5) userRepo.lockAccount(user.getId(), LocalDateTime.now().plusMinutes(30));
                audit.recordLogin(user.getId(), user.getUsername(), tenant.getId(), ip, ua, false, "Bad credentials");
                span.setStatus(StatusCode.ERROR, "Bad credentials");
                throw new UnauthorizedException("Invalid credentials");
            }

            userRepo.resetFailedAttempts(user.getId());
            userRepo.updateLastLogin(user.getId(), LocalDateTime.now());

            List<String> roles = userRoleRepo.findByUserId(user.getId()).stream()
                    .map(ur -> ur.getRole().getName()).toList();
            List<String> perms = permRepo.findPermissionsByUserId(user.getId()).stream()
                    .map(p -> p.getResource() + ":" + p.getAction()).toList();

            span.setAttribute("user.id",         user.getId().toString());
            span.setAttribute("user.roles_count", roles.size());
            span.setAttribute("user.perms_count", perms.size());

            CustomUserDetails ud = new CustomUserDetails(user, roles, perms);
            audit.recordLogin(user.getId(), user.getUsername(), tenant.getId(), ip, ua, true, null);
            span.setStatus(StatusCode.OK);

            log.info("Login successful for user={} tenant={} traceId={} spanId={}",
                    user.getUsername(), tenant.getCode(),
                    TraceContext.currentTraceId(), TraceContext.currentSpanId());

            return LoginResponse.builder()
                    .accessToken(jwtService.generateAccessToken(ud))
                    .refreshToken(jwtService.generateRefreshToken(ud))
                    .tokenType("Bearer").expiresIn(jwtConfig.getAccessTokenExpiry() / 1000)
                    .userId(user.getId()).username(user.getUsername()).email(user.getEmail())
                    .tenantCode(tenant.getCode()).roles(roles).permissions(perms).build();
        } finally {
            span.end();
        }
    }

    @Transactional
    public LoginResponse refresh(String refreshToken) {
        Span span = TraceContext.startSpan("auth.refresh");
        try (Scope ignored = span.makeCurrent()) {
            if (!jwtService.isTokenValid(refreshToken) || !jwtService.isRefreshToken(refreshToken))
                throw new UnauthorizedException("Invalid refresh token");

            User user = userRepo.findById(jwtService.extractUserId(refreshToken))
                    .orElseThrow(() -> new UnauthorizedException("User not found"));

            List<String> roles = userRoleRepo.findByUserId(user.getId()).stream()
                    .map(ur -> ur.getRole().getName()).toList();
            List<String> perms = permRepo.findPermissionsByUserId(user.getId()).stream()
                    .map(p -> p.getResource() + ":" + p.getAction()).toList();

            CustomUserDetails ud = new CustomUserDetails(user, roles, perms);
            span.setStatus(StatusCode.OK);

            return LoginResponse.builder()
                    .accessToken(jwtService.generateAccessToken(ud))
                    .refreshToken(jwtService.generateRefreshToken(ud))
                    .tokenType("Bearer").expiresIn(jwtConfig.getAccessTokenExpiry() / 1000)
                    .userId(user.getId()).username(user.getUsername()).email(user.getEmail())
                    .tenantCode(user.getTenant().getCode()).roles(roles).permissions(perms).build();
        } finally {
            span.end();
        }
    }

    @Transactional
    public void logout(String accessToken) {
        Span span = TraceContext.startSpan("auth.logout");
        try (Scope ignored = span.makeCurrent()) {
            jwtService.blacklistToken(accessToken);
            try {
                userRepo.findById(jwtService.extractUserId(accessToken)).ifPresent(u -> {
                    jwtService.invalidateRefreshToken(u.getId());
                    audit.recordLogout(u.getId(), u.getUsername(), u.getTenant().getId(), null);
                });
            } catch (Exception e) { log.debug("Logout cleanup: {}", e.getMessage()); }
            span.setStatus(StatusCode.OK);
        } finally {
            span.end();
        }
    }
}
