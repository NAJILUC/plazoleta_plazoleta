package com.pragma.plazoleta.api.mapper.response;

import com.pragma.plazoleta.api.dto.response.common.ErrorCode;
import com.pragma.plazoleta.model.user.getaways.exceptions.UserIntegrationError;
import org.springframework.stereotype.Component;

@Component
public class UserIntegrationErrorMapper {

    public ErrorCode toErrorCode(UserIntegrationError error) {
        return switch (error) {
            case USER_SERVICE_UNAVAILABLE -> ErrorCode.USER_SERVICE_UNAVAILABLE;
        };
    }
}
