package com.pragma.plazoleta.api.mapper.response;

import com.pragma.plazoleta.api.dto.response.common.ErrorCode;
import com.pragma.plazoleta.model.messaging.gateways.exceptions.MessagingIntegrationError;
import org.springframework.stereotype.Component;

@Component
public class MessagingIntegrationErrorMapper {

    public ErrorCode toErrorCode(MessagingIntegrationError error) {
        return switch (error) {
            case MESSAGING_SERVICE_UNAVAILABLE -> ErrorCode.MESSAGING_SERVICE_UNAVAILABLE;
            case CANNOT_SENT_SMS -> ErrorCode.MESSAGE_CANNOT_BE_SEND;
        };
    }
}
