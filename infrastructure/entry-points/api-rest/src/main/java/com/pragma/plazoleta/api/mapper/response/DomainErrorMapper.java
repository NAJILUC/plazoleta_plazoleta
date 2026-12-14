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
        };
    }
}
