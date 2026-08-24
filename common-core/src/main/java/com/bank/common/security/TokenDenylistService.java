package com.bank.common.security;

import com.bank.common.exception.AuthMessageCode;
import com.bank.common.exception.BusinessException;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenDenylistService {

    public static final String REASON_LOGOUT = "logout";
    public static final String REASON_ROTATED = "refresh_rotated";

    private final StringRedisTemplate redis;
    private final JwtProperties properties;

    public void revoke(Claims claims, String reason) {
        JwtProperties.Denylist config = properties.getDenylist();
        if (!config.isEnabled()) {
            log.warn("Denylist disabled, token (sub={}) was NOT revoked", claims.getSubject());
            return;
        }
        String jti = claims.getId();
        if (!StringUtils.hasText(jti)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, AuthMessageCode.TOKEN_NOT_REVOCABLE);
        }
        Duration ttl = remainingLifetime(claims.getExpiration());
        if (ttl.isZero()) {
            return;
        }
        try {
            redis.opsForValue().set(config.getKeyPrefix() + jti, reason, ttl);
        } catch (RuntimeException e) {
            log.error("Denylist write failed (jti={}): {}", jti, e.getMessage());
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, AuthMessageCode.REVOKE_FAILED);
        }
    }

    public boolean isRevoked(String jti) {
        JwtProperties.Denylist config = properties.getDenylist();
        if (!config.isEnabled() || !StringUtils.hasText(jti)) {
            return false;
        }
        try {
            return redis.hasKey(config.getKeyPrefix() + jti);
        } catch (RuntimeException e) {
            log.error("Denylist lookup failed (jti={}): {}, policy={}", jti, e.getMessage(),
                    config.isFailOpen() ? "fail-open, accepting the token" : "fail-closed, rejecting the token");
            return !config.isFailOpen();
        }
    }

    private Duration remainingLifetime(Date expiration) {
        if (expiration == null) {
            return Duration.ZERO;
        }
        Duration left = Duration.between(Instant.now(), expiration.toInstant());
        return left.isNegative() ? Duration.ZERO : left;
    }
}
