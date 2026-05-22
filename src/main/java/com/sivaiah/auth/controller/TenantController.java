package com.sivaiah.auth.controller;


import com.sivaiah.auth.dto.ApiResponse;
import com.sivaiah.auth.dto.CreateTenantRequest;
import com.sivaiah.auth.entity.Tenant;
import com.sivaiah.auth.service.impl.TenantService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor @Tag(name = "Tenants") @SecurityRequirement(name = "bearerAuth")
public class TenantController {

    private final TenantService svc;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Tenant>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(svc.getAll()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Tenant>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(svc.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Tenant>> create(@Valid @RequestBody CreateTenantRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Tenant created", svc.create(req)));
    }

    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Tenant>> toggle(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok("Status updated", svc.toggleActive(id)));
    }
}
