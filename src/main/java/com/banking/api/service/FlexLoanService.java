package com.banking.api.service;

import com.banking.api.dto.LoanQueryRequest;
import com.banking.api.dto.LoanRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class FlexLoanService {
    private final WebClient webClient;

    public FlexLoanService(@Qualifier("flexLoanServiceWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public String bookLoan(LoanRequest request) {
        return post("api/v1/bookloan", request);
    }

    public String queryLoan(LoanQueryRequest request) {
        return post("api/v1/queryLoan", request);
    }

    public String modifyLoan(LoanRequest request) {
        return post("api/v1/modifyLoan", request);
    }

    private String post(String path, Object request) {
        return webClient.post()
                .uri(path)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .switchIfEmpty(Mono.error(new IllegalStateException("Empty response from flex loan service")))
                .block();
    }
}
