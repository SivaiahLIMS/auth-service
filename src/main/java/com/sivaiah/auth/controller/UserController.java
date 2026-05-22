package com.sivaiah.auth.controller;


import com.sivaiah.auth.dto.*;
import com.sivaiah.auth.entity.User;
import com.sivaiah.auth.security.CustomUserDetails;
import com.sivaiah.auth.service.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/users")
@RequiredArgsConstructor @Tag(name = "Users") @SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserServiceImpl svc;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('users:read')")
    @Operation(summary = "List users in tenant")
    public ResponseEntity<ApiResponse<List<User>>> list(@AuthenticationPrincipal CustomUserDetails ud) {
        return ResponseEntity.ok(ApiResponse.ok(svc.getByTenant(ud.getTenantId())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('users:read')")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<User>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(svc.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('users:write')")
    @Operation(summary = "Create user")
    public ResponseEntity<ApiResponse<User>> create(@Valid @RequestBody CreateUserRequest req, @AuthenticationPrincipal CustomUserDetails ud) {
        return ResponseEntity.ok(ApiResponse.ok("User created", svc.create(ud.getTenantId(), req, ud.getUsername())));
    }

    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('users:delete')")
    @Operation(summary = "Deactivate user")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        svc.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok("User deactivated", null));
    }

    @PostMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('users:manage-roles')")
    @Operation(summary = "Assign role to user")
    public ResponseEntity<ApiResponse<Void>> assignRole(@PathVariable UUID id, @Valid @RequestBody AssignRoleRequest req, @AuthenticationPrincipal CustomUserDetails ud) {
        svc.assignRole(id, req.getRoleId(), ud.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("Role assigned", null));
    }

    @DeleteMapping("/{id}/roles/{roleId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('users:manage-roles')")
    @Operation(summary = "Remove role from user")
    public ResponseEntity<ApiResponse<Void>> removeRole(@PathVariable UUID id, @PathVariable UUID roleId) {
        svc.removeRole(id, roleId);
        return ResponseEntity.ok(ApiResponse.ok("Role removed", null));
    }
}
