package com.pragma.plazoleta.model.exceptions;

public class DishFromRestaurantNotFoundException extends RuntimeException {
    public DishFromRestaurantNotFoundException(String message) {
        super(message);
    }
}
