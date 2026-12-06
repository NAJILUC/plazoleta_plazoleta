package com.pragma.plazoleta.api.dto.response.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    //USERS
    USER_NOT_FOUND("US04", "El usuario no se encontró", HttpStatus.NOT_FOUND),
    USER_IS_NOT_OWNER("US05", "El usuario no es propietario", HttpStatus.BAD_REQUEST),
    USER_SERVICE_UNAVAILABLE("GE01", "Servicio de usuarios no disponible", HttpStatus.SERVICE_UNAVAILABLE),

    //GENERIC
    INVALID_FIELDS("GE01", "Campos inválidos", HttpStatus.BAD_REQUEST),

    ;

    private final String code;
    private final String description;
    private final HttpStatus httpStatus;
}
