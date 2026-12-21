package com.pragma.plazoleta.messagingconsumer;

import com.pragma.plazoleta.messagingconsumer.dto.request.CreateTraceabilityRequest;
import com.pragma.plazoleta.messagingconsumer.mapper.TraceabilityMapper;
import com.pragma.plazoleta.model.traceability.CreateTraceability;
import com.pragma.plazoleta.model.traceability.exceptions.TraceabilityIntegrationError;
import com.pragma.plazoleta.model.traceability.exceptions.TraceabilityIntegrationException;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Service
public class TraceabilityRestConsumer implements TraceabilityGateway {

    private final RestClient restClient;
    private final TraceabilityMapper messagingMapper;

    public TraceabilityRestConsumer(@Qualifier("getTraceabilityRestClient") RestClient restClient, TraceabilityMapper messagingMapper) {
        this.restClient = restClient;
        this.messagingMapper = messagingMapper;
    }

    @Override
    @CircuitBreaker(name = "traceabilityService")
    public void createTraceability(CreateTraceability createTraceability) {
        CreateTraceabilityRequest createTraceabilityRequest = messagingMapper.toRequest(createTraceability);
        try {
            String token = getCurrentToken();
            restClient
                    .post()
                    .uri("traceabilities")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(createTraceabilityRequest)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {

            log.error(exception.getResponseBodyAsString());

            int status = exception.getStatusCode().value();

            if (status == 400) {
                throw new TraceabilityIntegrationException(TraceabilityIntegrationError.INVALID_TRACEABILITY_DATA);
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new TraceabilityIntegrationException(TraceabilityIntegrationError.TRACEABILITY_SERVICE_UNAVAILABLE);
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new TraceabilityIntegrationException(TraceabilityIntegrationError.TRACEABILITY_SERVICE_UNAVAILABLE);
        }
    }

    private String getCurrentToken() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new IllegalStateException("No valid JWT found in security context");
        }

        return jwtAuthentication.getToken().getTokenValue();
    }
}
