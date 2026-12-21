package com.pragma.plazoleta.messagingconsumer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class TraceabilityRestConsumerConfig {

    private final String url;

    public TraceabilityRestConsumerConfig(@Value("${adapter.restconsumer.url.traceability-service}") String url) {
        this.url = url;
    }

    @Bean
    public RestClient getTraceabilityRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl(url)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

}
