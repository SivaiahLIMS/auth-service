package com.sivaiah.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
    private String secret;
    private long accessTokenExpiry = 900000;     // 15 min
    private long refreshTokenExpiry = 604800000; // 7 days
    private String issuer = "lims-auth-service";
    private String audience = "lims-services";
}
