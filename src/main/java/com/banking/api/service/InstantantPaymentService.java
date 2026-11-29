package com.banking.api.service;


import com.banking.api.dto.MsIsDnRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeoutException;

@Service
public class InstantantPaymentService {

    private final WebClient webClient;

    public InstantantPaymentService(@Qualifier("instantantPaymentServiceClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public ResponseEntity<String> sendPayment(Map<String, Object> request) {
        return post("/api/vi/sendpayment", request);
    }

    public ResponseEntity<String> sendMiisdn(MsIsDnRequest request) {
        return post("/api/vi/msisdn", request);
    }

    public ResponseEntity<String> registerInv(Map<String, Object> request) {
        return post("/api/vi/register_indvidual", request);
    }

    public ResponseEntity<String> registerCorp(Map<String, Object> request) {
        return post("/api/vi/register_company", request);
    }

    private ResponseEntity<String> post(String path, Object request) {
        return webClient.post()
                .uri(path)
                .bodyValue(request)
                .exchangeToMono(response -> response.bodyToMono(String.class)
                        .defaultIfEmpty("")
                        .map(body -> {
                            HttpHeaders headers = new HttpHeaders();
                            response.headers().contentType().ifPresent(headers::setContentType);
                            return new ResponseEntity<>(body, headers, response.statusCode());
                        }))
                .timeout(Duration.ofSeconds(60))
                .onErrorMap(WebClientRequestException.class,
                        ex -> new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                                "Instantant payment service is unavailable", ex))
                .onErrorMap(TimeoutException.class,
                        ex -> new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                                "Instanst payement service timed out", ex))
                .block();
    }


}
