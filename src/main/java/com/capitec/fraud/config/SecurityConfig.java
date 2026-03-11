package com.capitec.fraud.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Configuration
public class SecurityConfig {

    @Value("${security.api-key:}")
    private String expectedApiKey;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
        if (expectedApiKey == null || expectedApiKey.isBlank()) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/rules/**").permitAll()
                .anyRequest().authenticated());
        http.addFilterBefore(new ApiKeyFilter(expectedApiKey), AbstractPreAuthenticatedProcessingFilter.class);
        http.httpBasic(Customizer.withDefaults());
        return http.build();
    }

    static class ApiKeyFilter extends OncePerRequestFilter {
        private final String expected;
        ApiKeyFilter(String expected){ this.expected = expected; }
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {
            String key = request.getHeader("X-API-Key");
            if (Objects.equals(expected, key)) {
                Authentication auth = new ApiKeyAuthentication();
                SecurityContextHolder.getContext().setAuthentication(auth);
                filterChain.doFilter(request, response);
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Unauthorized");
            }
        }
    }

    static class ApiKeyAuthentication extends AbstractAuthenticationToken {
        ApiKeyAuthentication() { super(List.of(new SimpleGrantedAuthority("ROLE_API"))); setAuthenticated(true); }
        @Override public Object getCredentials() { return ""; }
        @Override public Object getPrincipal() { return "api-key"; }
    }
}
