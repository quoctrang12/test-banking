package com.bank.common.security;

import com.bank.common.exception.ApiMessageCode;
import com.bank.common.model.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

public final class RestAuthEntryPoints {

    private RestAuthEntryPoints() {
    }

    public static AuthenticationEntryPoint unauthorized(ObjectMapper mapper) {
        return (HttpServletRequest request, HttpServletResponse response, AuthenticationException ex) ->
                write(mapper, response, HttpStatus.UNAUTHORIZED, ApiMessageCode.UNAUTHORIZED);
    }

    public static AccessDeniedHandler accessDenied(ObjectMapper mapper) {
        return (HttpServletRequest request, HttpServletResponse response, org.springframework.security.access.AccessDeniedException ex) ->
                write(mapper, response, HttpStatus.FORBIDDEN, ApiMessageCode.ACCESS_DENIED);
    }

    private static void write(ObjectMapper mapper, HttpServletResponse response,
                              HttpStatus status, String code) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getOutputStream(), ApiResponse.error(status.value(), code));
    }
}
