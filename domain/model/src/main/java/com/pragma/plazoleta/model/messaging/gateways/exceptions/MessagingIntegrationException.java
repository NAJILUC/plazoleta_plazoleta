package com.pragma.plazoleta.model.messaging.gateways.exceptions;

public class MessagingIntegrationException extends RuntimeException {

    private final MessagingIntegrationError error;

    public MessagingIntegrationException(MessagingIntegrationError error) {
        this.error = error;
    }

    public MessagingIntegrationError getError() {
        return error;
    }
}
