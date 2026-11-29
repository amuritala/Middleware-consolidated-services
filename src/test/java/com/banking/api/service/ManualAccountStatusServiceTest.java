package com.banking.api.service;

import com.banking.api.dto.QueryManualStatusChangeRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ManualAccountStatusServiceTest {
    @Test
    void propagatesDownstreamFailure() {
        WebClient client = WebClient.builder()
                .exchangeFunction(request -> Mono.just(ClientResponse.create(HttpStatus.BAD_GATEWAY).build()))
                .build();
        assertThrows(WebClientResponseException.class,
                () -> new ManualAccountStatusService(client).query(new QueryManualStatusChangeRequest()));
    }

    @Test
    void rejectsEmptyResponse() {
        WebClient client = WebClient.builder()
                .exchangeFunction(request -> Mono.just(ClientResponse.create(HttpStatus.OK).build()))
                .build();
        assertThrows(IllegalStateException.class,
                () -> new ManualAccountStatusService(client).query(new QueryManualStatusChangeRequest()));
    }
}
