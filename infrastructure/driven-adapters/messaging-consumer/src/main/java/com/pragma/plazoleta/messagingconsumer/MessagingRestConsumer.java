package com.pragma.plazoleta.messagingconsumer;

import com.pragma.plazoleta.messagingconsumer.dto.request.MessageRequest;
import com.pragma.plazoleta.messagingconsumer.mapper.MessagingMapper;
import com.pragma.plazoleta.model.messaging.MessageModel;
import com.pragma.plazoleta.model.messaging.gateways.MessagingGateway;
import com.pragma.plazoleta.model.messaging.gateways.exceptions.MessagingIntegrationError;
import com.pragma.plazoleta.model.messaging.gateways.exceptions.MessagingIntegrationException;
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
public class MessagingRestConsumer implements MessagingGateway {

    private final RestClient restClient;
    private final MessagingMapper messagingMapper;

    public MessagingRestConsumer(@Qualifier("getMessagingRestClient")  RestClient restClient, MessagingMapper messagingMapper) {
        this.restClient = restClient;
        this.messagingMapper = messagingMapper;
    }

    @Override
    @CircuitBreaker(name = "messagingService")
    public void sendMessage(MessageModel messageModel) {
        MessageRequest messageRequest = messagingMapper.toMessageMapper(messageModel);
        try {
            String token = getCurrentToken();
            restClient
                    .post()
                    .uri("messages")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(messageRequest)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {

            int status = exception.getStatusCode().value();

            if (status == 400) {
                throw new MessagingIntegrationException(MessagingIntegrationError.CANNOT_SENT_SMS);
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new MessagingIntegrationException(MessagingIntegrationError.MESSAGING_SERVICE_UNAVAILABLE);
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new MessagingIntegrationException(MessagingIntegrationError.MESSAGING_SERVICE_UNAVAILABLE);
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
