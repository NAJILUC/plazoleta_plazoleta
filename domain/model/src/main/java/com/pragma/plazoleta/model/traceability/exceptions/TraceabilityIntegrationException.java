package com.pragma.plazoleta.model.traceability.exceptions;

public class TraceabilityIntegrationException extends RuntimeException {

    private final TraceabilityIntegrationError error;

    public TraceabilityIntegrationException(TraceabilityIntegrationError error) {
        this.error = error;
    }

    public TraceabilityIntegrationError getError() {
        return error;
    }
}
