package com.sivaiah.auth.service.impl;

import com.sivaiah.auth.entity.LoginAudit;
import com.sivaiah.auth.repository.LoginAuditRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final LoginAuditRepository repo;

    @Async
    public void recordLogin(UUID userId, String username, UUID tenantId,
                            String ip, String ua, boolean success, String reason) {
        repo.save(LoginAudit.builder().userId(userId).username(username).tenantId(tenantId)
                .ipAddress(ip).userAgent(ua).action("LOGIN").success(success).failureReason(reason).build());
    }

    @Async
    public void recordLogout(UUID userId, String username, UUID tenantId, String ip) {
        repo.save(LoginAudit.builder().userId(userId).username(username).tenantId(tenantId)
                .ipAddress(ip).action("LOGOUT").success(true).build());
    }

    public static String extractIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        return (xff != null && !xff.isBlank()) ? xff.split(",")[0].trim() : req.getRemoteAddr();
    }
}
