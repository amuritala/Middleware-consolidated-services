package com.banking.api.service;

import com.banking.api.dto.ManualStatusChangeRequest;
import com.banking.api.dto.QueryManualStatusChangeRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class ManualAccountStatusService {
    private final WebClient webClient;

    public ManualAccountStatusService(@Qualifier("manualAccountStatusServiceWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public String create(ManualStatusChangeRequest request) {
        return post("api/v1/createStatusChange", request);
    }

    public String query(QueryManualStatusChangeRequest request) {
        return post("api/v1/queryStatusChange", request);
    }

    public String modify(ManualStatusChangeRequest request) {
        return post("api/v1/modifyStatusChange", request);
    }

    private String post(String path, Object request) {
        return webClient.post()
                .uri(path)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .switchIfEmpty(Mono.error(new IllegalStateException("Empty response from manual account status service")))
                .block();
    }
}
