package com.sivaiah.auth.repository;

import com.sivaiah.auth.entity.LoginAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoginAuditRepository extends JpaRepository<LoginAudit, UUID> {
    Page<LoginAudit> findByUserId(UUID userId, Pageable pageable);
    Page<LoginAudit> findByTenantId(UUID tenantId, Pageable pageable);
}
