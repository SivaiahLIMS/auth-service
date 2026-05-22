package com.sivaiah.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name = "login_audits")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginAudit {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "user_id") private UUID userId;
    @Column(nullable = false, length = 100) private String username;
    @Column(name = "tenant_id") private UUID tenantId;
    @Column(name = "ip_address", length = 50) private String ipAddress;
    @Column(name = "user_agent", length = 500) private String userAgent;
    @Column(nullable = false, length = 50) private String action;
    @Column(nullable = false) private boolean success;
    @Column(name = "failure_reason", length = 200) private String failureReason;
    @CreationTimestamp @Column(name = "created_at", updatable = false) private LocalDateTime createdAt;
}

