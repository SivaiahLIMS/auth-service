package com.sivaiah.auth.controller;

import com.sivaiah.auth.dto.ApiResponse;
import com.sivaiah.auth.dto.LoginRequest;
import com.sivaiah.auth.dto.LoginResponse;
import com.sivaiah.auth.dto.RefreshTokenRequest;
import com.sivaiah.auth.service.impl.AuditService;
import com.sivaiah.auth.service.impl.AuthService;
import com.sivaiah.auth.security.CustomUserDetails;
import com.sivaiah.auth.utils.TraceContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT tokens")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest req, HttpServletRequest http) {
        LoginResponse r = authService.login(req, AuditService.extractIp(http), http.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.ok("Login successful", r));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshTokenRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", authService.refresh(req.getRefreshToken())));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and blacklist tokens")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String auth) {
        authService.logout(auth.substring(7));
        return ResponseEntity.ok(ApiResponse.ok("Logged out", null));
    }

    @GetMapping("/me")
    @Operation(summary = "Current user info with trace context")
    public ResponseEntity<ApiResponse<Map<String, Object>>> me(@AuthenticationPrincipal CustomUserDetails ud) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("userId",      ud.getUserId());
        info.put("username",    ud.getUsername());
        info.put("email",       ud.getEmail());
        info.put("firstName",   ud.getFirstName());
        info.put("lastName",    ud.getLastName());
        info.put("tenantId",    ud.getTenantId());
        info.put("tenantCode",  ud.getTenantCode());
        info.put("branchId",    ud.getBranchId());
        info.put("branchCode",  ud.getBranchCode());
        info.put("roles",       ud.getRoles());
        info.put("permissions", ud.getPermissions());
        info.put("traceId",     TraceContext.currentTraceId());
        info.put("spanId",      TraceContext.currentSpanId());
        return ResponseEntity.ok(ApiResponse.ok(info));
    }
}
