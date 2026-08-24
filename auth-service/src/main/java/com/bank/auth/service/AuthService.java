package com.bank.auth.service;

import com.bank.auth.data.entity.UserAccountEntity;
import com.bank.auth.data.repository.UserAccountRepository;
import com.bank.common.enumeration.Role;
import com.bank.common.exception.AuthMessageCode;
import com.bank.common.exception.BusinessException;
import com.bank.auth.model.request.LoginRequest;
import com.bank.auth.model.request.LogoutRequest;
import com.bank.auth.model.request.RefreshRequest;
import com.bank.auth.model.request.RegisterRequest;
import com.bank.common.model.dto.auth.TokenDto;
import com.bank.common.security.JwtProperties;
import com.bank.common.security.JwtService;
import com.bank.common.security.TokenDenylistService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String BEARER = "Bearer ";

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final TokenDenylistService tokenDenylistService;

    @Transactional(rollbackFor = Exception.class)
    public TokenDto register(RegisterRequest request) {
        if (repository.existsByUsernameAndActiveTrue(request.getUsername())) {
            throw new BusinessException(HttpStatus.CONFLICT, AuthMessageCode.USERNAME_EXISTS);
        }
        UserAccountEntity user = new UserAccountEntity();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);
        user.setEnabled(Boolean.TRUE);
        repository.save(user);
        return issue(user);
    }

    @Transactional(readOnly = true)
    public TokenDto login(LoginRequest request) {
        UserAccountEntity user = repository.findByUsernameAndActiveTrue(request.getUsername())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, AuthMessageCode.AUTH_INVALID));

        if (Boolean.FALSE.equals(user.getEnabled())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, AuthMessageCode.USER_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, AuthMessageCode.AUTH_INVALID);
        }
        return issue(user);
    }

    @Transactional(readOnly = true)
    public TokenDto refresh(RefreshRequest request) {
        Claims claims = parseTyped(request.getRefreshToken(), JwtService.TYPE_REFRESH,
                AuthMessageCode.INVALID_REFRESH_TOKEN);
        if (tokenDenylistService.isRevoked(claims.getId())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, AuthMessageCode.INVALID_REFRESH_TOKEN);
        }
        Long userId = ((Number) claims.get(JwtService.CLAIM_UID)).longValue();
        UserAccountEntity user = repository.findById(userId)
                .filter(u -> Boolean.TRUE.equals(u.getActive()))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, AuthMessageCode.INVALID_REFRESH_TOKEN));
        if (Boolean.FALSE.equals(user.getEnabled())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, AuthMessageCode.USER_DISABLED);
        }
        TokenDto issued = issue(user);
        tokenDenylistService.revoke(claims, TokenDenylistService.REASON_ROTATED);
        return issued;
    }

    public void logout(String authorizationHeader, LogoutRequest request) {
        if (!StringUtils.hasText(authorizationHeader) || !authorizationHeader.startsWith(BEARER)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, AuthMessageCode.INVALID_ACCESS_TOKEN);
        }
        Claims access = parseTyped(authorizationHeader.substring(BEARER.length()),
                JwtService.TYPE_ACCESS, AuthMessageCode.INVALID_ACCESS_TOKEN);
        tokenDenylistService.revoke(access, TokenDenylistService.REASON_LOGOUT);

        String refreshToken = request == null ? null : request.getRefreshToken();
        if (StringUtils.hasText(refreshToken)) {
            Claims refresh = parseTyped(refreshToken, JwtService.TYPE_REFRESH,
                    AuthMessageCode.INVALID_REFRESH_TOKEN);
            tokenDenylistService.revoke(refresh, TokenDenylistService.REASON_LOGOUT);
        }
    }

    private Claims parseTyped(String token, String expectedType, String messageCode) {
        Claims claims;
        try {
            claims = jwtService.parse(token);
        } catch (Exception e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, messageCode);
        }
        if (!expectedType.equals(claims.get(JwtService.CLAIM_TYPE, String.class))) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, messageCode);
        }
        return claims;
    }

    private TokenDto issue(UserAccountEntity user) {
        String access = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getRole().name());
        String refresh = jwtService.generateRefreshToken(user.getId(), user.getUsername(), user.getRole().name());
        return TokenDto.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .tokenType("Bearer")
                .expiresInMinutes(jwtProperties.getAccessTtlMinutes())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
