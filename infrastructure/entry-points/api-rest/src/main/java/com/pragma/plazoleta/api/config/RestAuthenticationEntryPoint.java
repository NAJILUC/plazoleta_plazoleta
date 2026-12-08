package com.pragma.plazoleta.api.config;

import com.pragma.plazoleta.api.dto.response.common.ErrorCode;
import com.pragma.plazoleta.api.dto.response.common.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {


        log.error("Authentication failed");
        log.error("Request URI: {}", request.getRequestURI());
        log.error("Exception: {}", authException.getClass().getName());
        log.error("Message: {}", authException.getMessage());

        if (authException.getCause() != null) {
            log.error("Cause: {}", authException.getCause().getMessage());
        }
        ErrorCode errorCode = ErrorCode.AUTHENTICATION_REQUIRED;

        ErrorResponse errorResponse = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        response.setStatus(errorCode.getHttpStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }

}
