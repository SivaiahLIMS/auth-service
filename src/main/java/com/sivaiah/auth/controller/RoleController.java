package com.sivaiah.auth.controller;

import com.sivaiah.auth.dto.*;
import com.sivaiah.auth.entity.Role;
import com.sivaiah.auth.security.CustomUserDetails;

import com.sivaiah.auth.service.impl.RoleService;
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

@RestController @RequestMapping("/api/v1/roles")
@RequiredArgsConstructor @Tag(name = "Roles") @SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleService svc;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('roles:read')")
    public ResponseEntity<ApiResponse<List<Role>>> list(@AuthenticationPrincipal CustomUserDetails ud) {
        return ResponseEntity.ok(ApiResponse.ok(svc.getByTenant(ud.getTenantId())));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('roles:write')")
    public ResponseEntity<ApiResponse<Role>> create(@Valid @RequestBody CreateRoleRequest req, @AuthenticationPrincipal CustomUserDetails ud) {
        return ResponseEntity.ok(ApiResponse.ok("Role created", svc.create(ud.getTenantId(), req)));
    }

    @PostMapping("/{roleId}/permissions/{permId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('roles:manage-permissions')")
    public ResponseEntity<ApiResponse<Void>> addPerm(@PathVariable UUID roleId, @PathVariable UUID permId) {
        svc.addPermission(roleId, permId);
        return ResponseEntity.ok(ApiResponse.ok("Permission added", null));
    }

    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('roles:delete')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID roleId) {
        svc.delete(roleId);
        return ResponseEntity.ok(ApiResponse.ok("Role deleted", null));
    }
}
