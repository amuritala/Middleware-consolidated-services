package com.banking.api.service;

import com.banking.api.dto.QueryCurrencyExchangeRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class ExchangeRateService {
    private final WebClient webClient;

    public ExchangeRateService(@Qualifier("exchangeRateServiceWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public String queryExchangeRate(QueryCurrencyExchangeRequest request) {
        return post("api/v1/exchangerate", request);
    }

    private String post(String path, Object request) {
        return webClient.post()
                .uri(path)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .switchIfEmpty(Mono.error(new IllegalStateException("Empty response from exchange rate service")))
                .block();
    }
}
