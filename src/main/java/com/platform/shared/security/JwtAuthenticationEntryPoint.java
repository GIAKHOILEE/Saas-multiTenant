package com.platform.shared.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.shared.base.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom entry point for unauthorized requests.
 * Returns a consistent JSON error response instead of redirecting to a login
 * page.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());

        ApiResponse<Void> body = ApiResponse.error(
                "Authentication required",
                ApiResponse.ErrorDetails.builder()
                        .code("UNAUTHORIZED")
                        .detail(authException.getMessage())
                        .build());

        objectMapper.findAndRegisterModules();
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
