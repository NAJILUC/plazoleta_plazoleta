package com.pragma.plazoleta.model.user.getaways.exceptions;

public class UserIntegrationException extends RuntimeException {

    private final UserIntegrationError error;

    public UserIntegrationException(UserIntegrationError error) {
        this.error = error;
    }

    public UserIntegrationError getError() {
        return error;
    }
}
