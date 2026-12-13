package com.pragma.plazoleta.model.exceptions;

public enum DomainError {
    USER_NOT_FOUND,
    USER_IS_NOT_OWNER,
    RESTAURANT_NOT_FOUND,
    CATEGORY_NOT_FOUND,
    DISH_NOT_FOUND,
    DISH_NOT_FROM_RESTAURANT,
    CLIENT_HAS_AN_ACTIVE_ORDER,
    INVALID_DISHES
}