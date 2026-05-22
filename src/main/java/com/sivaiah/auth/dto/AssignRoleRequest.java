package com.sivaiah.auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AssignRoleRequest {
    @NotNull private UUID userId;
    @NotNull private UUID roleId;
}
