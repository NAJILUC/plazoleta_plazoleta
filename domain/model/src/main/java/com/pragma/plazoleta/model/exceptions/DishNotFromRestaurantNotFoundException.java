package com.pragma.plazoleta.model.exceptions;

public class DishNotFromRestaurantNotFoundException extends RuntimeException {
    public DishNotFromRestaurantNotFoundException(String message) {
        super(message);
    }
}
