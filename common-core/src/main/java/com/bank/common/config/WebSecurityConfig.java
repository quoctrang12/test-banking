package com.bank.common.config;

import com.bank.common.security.ApiSecurityProperties;
import com.bank.common.security.JwtAuthenticationFilter;
import com.bank.common.security.JwtService;
import com.bank.common.security.RestAuthEntryPoints;
import com.bank.common.security.TokenDenylistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@EnableConfigurationProperties(ApiSecurityProperties.class)
public class WebSecurityConfig {

    private static final String[] ALWAYS_PUBLIC = {
            "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/actuator/**"
    };

    private final JwtService jwtService;

    private final TokenDenylistService tokenDenylistService;

    private final ObjectMapper objectMapper;

    private final ApiSecurityProperties properties;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(publicPaths()).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(RestAuthEntryPoints.unauthorized(objectMapper))
                        .accessDeniedHandler(RestAuthEntryPoints.accessDenied(objectMapper)))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, tokenDenylistService),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private String[] publicPaths() {
        List<String> paths = new ArrayList<>(Arrays.asList(ALWAYS_PUBLIC));
        paths.addAll(properties.getPublicPaths());
        return paths.toArray(new String[0]);
    }
}
