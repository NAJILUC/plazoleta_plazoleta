package com.pragma.plazoleta.api.mapper.response;

import com.pragma.plazoleta.api.dto.response.common.ErrorCode;
import com.pragma.plazoleta.model.traceability.exceptions.TraceabilityIntegrationError;
import org.springframework.stereotype.Component;

@Component
public class TraceabilityIntegrationErrorMapper {

    public ErrorCode toErrorCode(TraceabilityIntegrationError error) {
        return switch (error) {
            case TRACEABILITY_SERVICE_UNAVAILABLE -> ErrorCode.TRACEABILITY_SERVICE_UNAVAILABLE;
            case INVALID_TRACEABILITY_DATA -> ErrorCode.INVALID_TRACEABILITY_DATA;
        };
    }
}
