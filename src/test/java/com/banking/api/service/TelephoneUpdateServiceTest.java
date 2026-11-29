package com.banking.api.service;

import com.banking.api.dto.TelephoneUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TelephoneUpdateServiceTest {
    @Test
    void preservesDownstreamFailureStatusAndBody() {
        WebClient client = WebClient.builder()
                .baseUrl("http://account-class-service")
                .exchangeFunction(request -> Mono.just(ClientResponse.create(HttpStatus.BAD_REQUEST)
                        .header("Content-Type", "text/plain")
                        .body("Invalid telephone")
                        .build()))
                .build();

        var response = new AccountClassService(client).updateTelephone(new TelephoneUpdateRequest());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid telephone", response.getBody());
    }
}
