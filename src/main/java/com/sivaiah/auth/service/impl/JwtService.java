package com.sivaiah.auth.service.impl;

import com.sivaiah.auth.config.JwtConfig;
import com.sivaiah.auth.security.CustomUserDetails;
import com.sivaiah.auth.utils.TraceContext;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class JwtService {

    private static final String BL_PREFIX = "token:blacklist:";
    private static final String RT_PREFIX = "token:refresh:";

    private final JwtConfig cfg;
    private final RedisTemplate<String, String> redis;

    public String generateAccessToken(CustomUserDetails u) {
        Map<String, Object> claims = new HashMap<>();

        // Core identity
        claims.put("userId",     u.getUserId().toString());
        claims.put("tenantId",   u.getTenantId().toString());
        claims.put("tenantCode", u.getTenantCode());
        claims.put("type",       "access");

        // Branch context (nullable)
        if (u.getBranchId() != null) {
            claims.put("branchId",   u.getBranchId().toString());
            claims.put("branchCode", u.getBranchCode());
        }

        // User detail sub-object
        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("email",     u.getEmail());
        userDetails.put("firstName", u.getFirstName());
        userDetails.put("lastName",  u.getLastName());
        claims.put("userDetails", userDetails);

        // Roles (without ROLE_ prefix) and permissions
        claims.put("roles",       u.getRoles());
        claims.put("permissions", u.getPermissions());

        // Embed current trace/span IDs so downstream services can correlate
        String traceId = TraceContext.currentTraceId();
        String spanId  = TraceContext.currentSpanId();
        if (traceId != null && !traceId.isBlank()) {
            claims.put("traceId", traceId);
            claims.put("spanId",  spanId);
        }

        return build(claims, u.getUsername(), cfg.getAccessTokenExpiry());
    }

    public String generateRefreshToken(CustomUserDetails u) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId",   u.getUserId().toString());
        claims.put("tenantId", u.getTenantId().toString());
        claims.put("type",     "refresh");
        String token = build(claims, u.getUsername(), cfg.getRefreshTokenExpiry());
        redis.opsForValue().set(RT_PREFIX + u.getUserId(), token, cfg.getRefreshTokenExpiry(), TimeUnit.MILLISECONDS);
        return token;
    }

    private String build(Map<String, Object> claims, String subject, long expiry) {
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(cfg.getIssuer())
                .audience().add(cfg.getAudience()).and()
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiry))
                .id(UUID.randomUUID().toString())
                .signWith(key(), Jwts.SIG.HS512)
                .compact();
    }

    public boolean isTokenValid(String token) {
        try { return !isExpired(token); } catch (JwtException | IllegalArgumentException e) { return false; }
    }

    public boolean isAccessToken(String t)  { return "access".equals(claim(t, "type")); }
    public boolean isRefreshToken(String t) { return "refresh".equals(claim(t, "type")); }

    public UUID   extractUserId(String t)   { return UUID.fromString(claim(t, "userId")); }
    public UUID   extractTenantId(String t) { return UUID.fromString(claim(t, "tenantId")); }
    public String extractUsername(String t) { return parse(t).getSubject(); }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String t) {
        Object r = parse(t).get("roles");
        return r instanceof List ? (List<String>) r : Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractPermissions(String t) {
        Object p = parse(t).get("permissions");
        return p instanceof List ? (List<String>) p : Collections.emptyList();
    }

    public boolean isTokenBlacklisted(String t) { return Boolean.TRUE.equals(redis.hasKey(BL_PREFIX + t)); }

    public void blacklistToken(String t) {
        long ttl = ttl(t);
        if (ttl > 0) redis.opsForValue().set(BL_PREFIX + t, "1", ttl, TimeUnit.MILLISECONDS);
    }

    public void invalidateRefreshToken(UUID userId) { redis.delete(RT_PREFIX + userId); }

    private boolean isExpired(String t) { return parse(t).getExpiration().before(new Date()); }

    private long ttl(String t) {
        try { return Math.max(0, parse(t).getExpiration().getTime() - System.currentTimeMillis()); }
        catch (Exception e) { return 0; }
    }

    private String claim(String t, String key) { return parse(t).get(key, String.class); }

    private Claims parse(String t) {
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(t).getPayload();
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(cfg.getSecret()));
    }
}

