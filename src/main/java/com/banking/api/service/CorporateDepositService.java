package com.banking.api.service;

import com.banking.api.dto.CorporateDepositRequest;
import com.banking.api.dto.QueryCorpDepositRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class CorporateDepositService {
    private final WebClient webClient;

    public CorporateDepositService(@Qualifier("corporateDepositServiceWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public String bookCorpDeposit(CorporateDepositRequest request) {
        return post("api/v1/bookCorpDeposit", request);
    }

    public String queryCorpDeposit(QueryCorpDepositRequest request) {
        return post("api/v1/queryCorpDeposit", request);
    }

    public String modifyCorpDeposit(CorporateDepositRequest request) {
        return post("api/v1/modifyCorpDeposit", request);
    }

    private String post(String path, Object request) {
        return webClient.post()
                .uri(path)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .switchIfEmpty(Mono.error(new IllegalStateException("Empty response from corporate deposit service")))
                .block();
    }
}
