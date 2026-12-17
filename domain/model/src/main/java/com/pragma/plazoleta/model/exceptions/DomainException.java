package com.pragma.plazoleta.model.exceptions;

public class DomainException extends RuntimeException {

    private final DomainError error;

    public DomainException(DomainError error) {
        this.error = error;
    }

    public DomainError getError() {
        return error;
    }
}
