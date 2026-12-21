package com.pragma.plazoleta.api.mapper.response;

import com.pragma.plazoleta.api.dto.response.common.ErrorCode;
import com.pragma.plazoleta.model.exceptions.DomainError;
import org.springframework.stereotype.Component;

@Component
public class DomainErrorMapper {

    public ErrorCode toErrorCode(DomainError error) {
        return switch (error) {
            case USER_NOT_FOUND -> ErrorCode.USER_NOT_FOUND;
            case USER_IS_NOT_OWNER -> ErrorCode.USER_IS_NOT_OWNER;
            case RESTAURANT_NOT_FOUND -> ErrorCode.RESTAURANT_NOT_FOUND;
            case CATEGORY_NOT_FOUND -> ErrorCode.CATEGORY_NOT_FOUND;
            case DISH_NOT_FOUND -> ErrorCode.DISH_NOT_FOUND;
            case DISH_NOT_FROM_RESTAURANT -> ErrorCode.DISH_NOT_FROM_RESTAURANT;
            case INVALID_DISHES -> ErrorCode.INVALID_DISHES_DATA;
            case CLIENT_HAS_AN_ACTIVE_ORDER -> ErrorCode.CLIENT_ACTIVE_ORDER;
            case UNRELATED_EMPLOYEE -> ErrorCode.UNRELATED_EMPLOYEE;
            case INVALID_ORDER_STATUS -> ErrorCode.INVALID_ORDER_STATUS;
            case ORDER_NOT_FOUND -> ErrorCode.ORDER_NOT_FOUND;
            case ORDER_FROM_ANOTHER_RESTAURANT -> ErrorCode.ORDER_FROM_ANOTHER_RESTAURANT;
            case ORDER_ALREADY_ASSIGN -> ErrorCode.ORDER_ALREADY_ASSIGN;
            case ORDER_CANNOT_BE_ASSIGNED -> ErrorCode.ORDER_CANNOT_BE_ASSIGNED;
            case USER_IS_NOT_CLIENT -> ErrorCode.USER_IS_NOT_CLIENT;
            case ORDER_CANNOT_BE_READY -> ErrorCode.ORDER_CANNOT_BE_READY;
            case USER_IS_NOT_THE_CHEF -> ErrorCode.USER_IS_NOT_THE_CHEF;
            case USER_CANNOT_UPDATE_ORDER -> ErrorCode.USER_CANNOT_UPDATE_ORDER;
            case ORDER_CANNOT_BE_DELIVERED -> ErrorCode.ORDER_CANNOT_BE_DELIVERED;
            case INVALID_PIN -> ErrorCode.INVALID_PIN;
            case INVALID_CLIENT -> ErrorCode.INVALID_CLIENT;
            case ORDER_CANNOT_BE_CANCEL -> ErrorCode.ORDER_CANNOT_BE_CANCEL;
            case USER_HAS_NOT_RESTAURANT -> ErrorCode.USER_HAS_NOT_RESTAURANT;
        };
    }
}
