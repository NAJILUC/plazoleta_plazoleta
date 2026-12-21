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
    UNRELATED_EMPLOYEE("US06", "El empleado no esta relacionado a un restaurante", HttpStatus.BAD_REQUEST),
    USER_IS_NOT_CLIENT("US07", "El usuario no es cliente", HttpStatus.BAD_REQUEST),

    // EXTERNAL
    USER_SERVICE_UNAVAILABLE("EX01", "Servicio de usuarios no disponible", HttpStatus.SERVICE_UNAVAILABLE),
    PLAZOLETA_SERVICE_UNAVAILABLE("EX02", "Servicio de plazoleta no disponible", HttpStatus.SERVICE_UNAVAILABLE),
    MESSAGE_CANNOT_BE_SEND("EX03", "No pudo enviarse el mensaje", HttpStatus.BAD_REQUEST),
    MESSAGING_SERVICE_UNAVAILABLE("EX04", "Servicio de mensajeria no disponible", HttpStatus.SERVICE_UNAVAILABLE),
    TRACEABILITY_SERVICE_UNAVAILABLE("EX05", "Servicio de trazabilidad no disponible", HttpStatus.SERVICE_UNAVAILABLE),
    INVALID_TRACEABILITY_DATA("EX06", "Error en la data al crear la trazabilidad", HttpStatus.BAD_REQUEST),

    //RESTAURANTS
    RESTAURANT_NOT_FOUND("RE01", "No se encontro restaurante", HttpStatus.NOT_FOUND),
    USER_HAS_NOT_RESTAURANT("RE02", "El usuario no tiene restaurante asignado", HttpStatus.NOT_FOUND),

    //CATEGORY
    CATEGORY_NOT_FOUND("CA01", "Categoría no encontrada", HttpStatus.NOT_FOUND),

    //DISH
    DISH_NOT_FOUND("DI01", "Plato no encontrado", HttpStatus.NOT_FOUND),
    DISH_NOT_FROM_RESTAURANT("DI02", "El plato no pertenece a ese restaurante", HttpStatus.BAD_REQUEST),

    //GENERIC
    INVALID_FIELDS("GE01", "Campos inválidos", HttpStatus.BAD_REQUEST),

    // SECURITY
    ACCESS_DENIED("SE02", "No tienes permisos para realizar esta operación", HttpStatus.FORBIDDEN),
    AUTHENTICATION_REQUIRED("SE03", "Se requiere una autenticación válida", HttpStatus.UNAUTHORIZED),

    // ORDER
    INVALID_DISHES_DATA("OR01", "Hay al menos un plato que no pertenece al restaurante o no existe", HttpStatus.BAD_REQUEST),
    CLIENT_ACTIVE_ORDER("OR02", "El usuario tiene un pedido activo actualmente", HttpStatus.BAD_REQUEST),
    INVALID_ORDER_STATUS("OR03", "El estado de orden es invalido", HttpStatus.BAD_REQUEST),
    ORDER_NOT_FOUND("OR04", "No se encontro la orden", HttpStatus.NOT_FOUND),
    ORDER_FROM_ANOTHER_RESTAURANT("OR05", "La orden no pertenece al restaurante del que el usuario esta asignado", HttpStatus.BAD_REQUEST),
    ORDER_ALREADY_ASSIGN("OR06", "La orden ya se encuentra asignada a otro empleado", HttpStatus.BAD_REQUEST),
    ORDER_CANNOT_BE_ASSIGNED("OR7", "La orden no pudo ser asignada", HttpStatus.BAD_REQUEST),
    ORDER_CANNOT_BE_READY("OR8", "La orden no puede marcarse como lista", HttpStatus.BAD_REQUEST),
    USER_IS_NOT_THE_CHEF("OR9", "El usuario no es el chef de la orden", HttpStatus.BAD_REQUEST),
    USER_CANNOT_UPDATE_ORDER("OR10", "El usuario no pertenece al restaurante donde se realizo el pedido", HttpStatus.BAD_REQUEST),
    ORDER_CANNOT_BE_DELIVERED("OR11", "La orden no puede marcarse como entregada", HttpStatus.BAD_REQUEST),
    INVALID_PIN("OR12", "El pin de la orden es incorrecto", HttpStatus.BAD_REQUEST),
    INVALID_CLIENT("OR13", "La orden no pertenece al cliente", HttpStatus.BAD_REQUEST),
    ORDER_CANNOT_BE_CANCEL("OR14", "El pedido no puede ser cancelado", HttpStatus.BAD_REQUEST)
    ;

    private final String code;
    private final String description;
    private final HttpStatus httpStatus;
}
