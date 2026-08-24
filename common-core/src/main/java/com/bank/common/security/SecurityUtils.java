package com.bank.common.security;

import com.bank.common.enumeration.Role;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.Optional;

public final class SecurityUtils {

    public static final String SYSTEM = "SYSTEM";

    private SecurityUtils() {
    }

    public static Optional<AuthPrincipal> currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthPrincipal) {
            return Optional.of((AuthPrincipal) auth.getPrincipal());
        }
        return Optional.empty();
    }

    public static Optional<Long> currentUserId() {
        return currentUser().map(AuthPrincipal::getUserId);
    }

    public static Optional<String> currentUsername() {
        return currentUser().map(AuthPrincipal::getUsername);
    }

    public static boolean isAdmin() {
        return currentUser().map(p -> Role.ADMIN.name().equals(p.getRole())).orElse(false);
    }

    public static boolean isSystem() {
        return currentUser().map(p -> SYSTEM.equals(p.getRole())).orElse(false);
    }

    public static void runAsSystem(Runnable task) {
        SecurityContext previous = SecurityContextHolder.getContext();
        try {
            SecurityContext ctx = SecurityContextHolder.createEmptyContext();
            ctx.setAuthentication(new UsernamePasswordAuthenticationToken(
                    new AuthPrincipal(null, SYSTEM, SYSTEM),
                    null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + SYSTEM))));
            SecurityContextHolder.setContext(ctx);
            task.run();
        } finally {
            SecurityContextHolder.setContext(previous);
        }
    }
}
