package com.sivaiah.auth.controller;

import com.sivaiah.auth.dto.ApiResponse;
import com.sivaiah.auth.entity.Permission;

import com.sivaiah.auth.service.impl.PermissionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor @Tag(name = "Permissions") @SecurityRequirement(name = "bearerAuth")
public class PermissionController {

    private final PermissionService svc;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('permissions:read')")
    public ResponseEntity<ApiResponse<List<Permission>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(svc.getAll()));
    }

    @GetMapping("/role/{roleId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('permissions:read')")
    public ResponseEntity<ApiResponse<List<Permission>>> byRole(@PathVariable UUID roleId) {
        return ResponseEntity.ok(ApiResponse.ok(svc.getByRole(roleId)));
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Permission>> create(
            @RequestParam String resource, @RequestParam String action,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(ApiResponse.ok("Created", svc.create(resource, action, description)));
    }
}
