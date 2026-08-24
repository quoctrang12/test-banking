package com.bank.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class JwtService {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";
    public static final String CLAIM_TYPE = "typ";
    public static final String CLAIM_UID = "uid";
    public static final String CLAIM_ROLE = "role";

    private final JwtProperties props;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Long userId, String username, String role) {
        long ttl = TimeUnit.MINUTES.toMillis(props.getAccessTtlMinutes());
        return build(userId, username, role, TYPE_ACCESS, ttl);
    }

    public String generateRefreshToken(Long userId, String username, String role) {
        long ttl = TimeUnit.MINUTES.toMillis(props.getAccessTtlMinutes())
                + TimeUnit.DAYS.toMillis(props.getRefreshTtlDays());
        return build(userId, username, role, TYPE_REFRESH, ttl);
    }

    private String build(Long userId, String username, String role, String type, long ttlMillis) {
        long now = System.currentTimeMillis();
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_UID, userId);
        claims.put(CLAIM_ROLE, role);
        claims.put(CLAIM_TYPE, type);
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(username)
                .addClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + ttlMillis))
                .signWith(key())
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
