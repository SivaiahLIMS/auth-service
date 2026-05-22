package com.sivaiah.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Username is required") private String username;
    @NotBlank(message = "Password is required") private String password;
    @NotBlank(message = "Tenant code is required") private String tenantCode;
}
