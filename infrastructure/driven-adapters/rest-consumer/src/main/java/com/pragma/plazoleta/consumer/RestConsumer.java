package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.exceptions.UserIsNotOwnerException;
import com.pragma.plazoleta.model.exceptions.UserNotFoundException;
import com.pragma.plazoleta.model.exceptions.UserServiceUnavailableException;
import com.pragma.plazoleta.model.user.getaways.UserGateway;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class RestConsumer implements UserGateway {

    private final RestClient restClient;

    public RestConsumer(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    @CircuitBreaker(name = "usersService")
    public void validateOwner(Long userId) {
        try {
            restClient
                    .get()
                    .uri("/users/{userId}/validate-owner", userId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException exception) {

            int status = exception.getStatusCode().value();

            if (status == 400) {
                throw new UserIsNotOwnerException("User is not an owner");
            }
            if (status == 404) {
                throw new UserNotFoundException("User not found");
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new UserServiceUnavailableException("User service is unavailable");
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new UserServiceUnavailableException(
                    "User service is unavailable"
            );
        }
    }
}
