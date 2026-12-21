package com.pragma.plazoleta.api.config;

import com.pragma.plazoleta.api.dto.response.common.ErrorCode;
import com.pragma.plazoleta.api.dto.response.common.ErrorResponse;
import com.pragma.plazoleta.api.mapper.response.DomainErrorMapper;
import com.pragma.plazoleta.api.mapper.response.MessagingIntegrationErrorMapper;
import com.pragma.plazoleta.api.mapper.response.TraceabilityIntegrationErrorMapper;
import com.pragma.plazoleta.api.mapper.response.UserIntegrationErrorMapper;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.messaging.gateways.exceptions.MessagingIntegrationException;
import com.pragma.plazoleta.model.traceability.exceptions.TraceabilityIntegrationException;
import com.pragma.plazoleta.model.user.getaways.exceptions.UserIntegrationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final DomainErrorMapper domainErrorMapper;
    private final UserIntegrationErrorMapper userIntegrationErrorMapper;
    private final MessagingIntegrationErrorMapper messagingIntegrationErrorMapper;
    private final TraceabilityIntegrationErrorMapper traceabilityIntegrationErrorMapper;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> fields = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        fields.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        ErrorCode errorCode = ErrorCode.INVALID_FIELDS;

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription(),
                fields
        );

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(
            DomainException exception) {

        ErrorCode errorCode = domainErrorMapper.toErrorCode(
                exception.getError()
        );

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        log.warn("Error de dominio: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(UserIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrationException(
            UserIntegrationException exception) {

        ErrorCode errorCode = userIntegrationErrorMapper.toErrorCode(
                exception.getError()
        );

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        log.error("Error de integración: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(MessagingIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleMessagingIntegrationException(
            MessagingIntegrationException exception) {

        ErrorCode errorCode = messagingIntegrationErrorMapper.toErrorCode(
                exception.getError()
        );

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        log.error("Error de integración con mensajeria: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(TraceabilityIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleTraceabilityIntegrationException(
            TraceabilityIntegrationException exception) {

        ErrorCode errorCode = traceabilityIntegrationErrorMapper.toErrorCode(
                exception.getError()
        );

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        log.error("Error de integración con trazabilidad: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }
}
