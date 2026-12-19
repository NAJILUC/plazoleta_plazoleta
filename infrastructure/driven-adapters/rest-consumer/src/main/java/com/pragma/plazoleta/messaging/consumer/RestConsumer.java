package com.pragma.plazoleta.messaging.consumer;

import com.pragma.plazoleta.messaging.consumer.dto.response.ClientUserDataResponse;
import com.pragma.plazoleta.messaging.consumer.mapper.ClientUserDataMapper;
import com.pragma.plazoleta.model.exceptions.DomainError;
import com.pragma.plazoleta.model.exceptions.DomainException;
import com.pragma.plazoleta.model.user.ClientUserData;
import com.pragma.plazoleta.model.user.getaways.UserGateway;
import com.pragma.plazoleta.model.user.getaways.exceptions.UserIntegrationError;
import com.pragma.plazoleta.model.user.getaways.exceptions.UserIntegrationException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class RestConsumer implements UserGateway {

    private final RestClient restClient;
    private final ClientUserDataMapper clientUserDataMapper;

    public RestConsumer(@Qualifier("getRestClient") RestClient restClient, ClientUserDataMapper clientUserDataMapper) {
        this.restClient = restClient;
        this.clientUserDataMapper = clientUserDataMapper;
    }

    @Override
    @CircuitBreaker(name = "usersService")
    public void validateOwner(Long userId) {
        try {
            String token = getCurrentToken();
            restClient
                    .get()
                    .uri("users/{userId}/validate-owner", userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException exception) {

            int status = exception.getStatusCode().value();

            if (status == 400) {
                throw new DomainException(DomainError.USER_IS_NOT_OWNER);
            }
            if (status == 404) {
                throw new DomainException(DomainError.USER_NOT_FOUND);
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
        }
    }

    @Override
    @CircuitBreaker(name = "usersService")
    public ClientUserData getClientData(Long userId) {
        try {
            String token = getCurrentToken();
            ClientUserDataResponse clientUserDataResponse = restClient
                    .get()
                    .uri("users/{userId}/client", userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(ClientUserDataResponse.class);
            return clientUserDataMapper.toClientUserData(clientUserDataResponse);
        } catch (RestClientResponseException exception) {

            int status = exception.getStatusCode().value();

            if (status == 400) {
                throw new DomainException(DomainError.USER_IS_NOT_CLIENT);
            }
            if (status == 404) {
                throw new DomainException(DomainError.USER_NOT_FOUND);
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
        }
    }

    @Override
    @CircuitBreaker(name = "usersService")
    public ClientUserData getClientLoggedData() {
        try {
            String token = getCurrentToken();
            ClientUserDataResponse clientUserDataResponse = restClient
                    .get()
                    .uri("users/client-logged")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(ClientUserDataResponse.class);
            return clientUserDataMapper.toClientUserData(clientUserDataResponse);
        } catch (RestClientResponseException exception) {

            int status = exception.getStatusCode().value();

            if (status == 400) {
                throw new DomainException(DomainError.USER_IS_NOT_CLIENT);
            }
            if (status == 404) {
                throw new DomainException(DomainError.USER_NOT_FOUND);
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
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
