package com.banking.api.service;

import com.banking.api.dto.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


@Service
@Slf4j
public class CustomerService {
    public String serviceName = "Customer Service";
    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    public CustomerService(@Qualifier("customerWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public CustomerResponse createCustomer(CustomerCreateRequest request) {
        log.info("Creating customer with fullname: {}", request.getFullname());
        return post("/api/v1/createcust", request, "creating customer");
    }

    public CustomerResponse queryCustomer(CustomerNumberRequest request) {
        return post("/api/v1/QueryCustomer", request, "querying customer");
    }

    public CustomerResponse queryAmountBlock(AmtBlockNoRequest request) {
        return post("/api/v1/QueryAmtBlk", request, "querying amount block");
    }

    public CustomerResponse createJointCustomer(CreateCorporateRequest request) {
        return post("/api/v1/CreateCustomerJoint", request, "creating joint customer");
    }

    public CustomerResponse createCorporateCustomer(CreateCorporateRequest request) {
        return post("/api/v1/CreateCustomerCorp", request, "creating corporate customer");
    }

    public CustomerResponse amountBlock(AmountBlockRequest request) {
        return post("/api/v1/AmtBlock", request, "creating amount block");
    }

    public CustomerResponse accountDetails(CustomerAccountDetailsRequest request) {
        return post("/api/v1/AccDetails", request, "querying customer account details");
    }


    public CustomerResponse closeAmountBlock(CloseAmtBlockRequest request) {
        return post("/api/v1/closeAmtBlock", request, "closing an amount block");
    }

    public CustomerResponse deleteAmountBlock(DeleteAmtBlockRequest request) {
        return post("/api/v1/DeleteAmtBlock", request, "deleting an amount block");
    }

    public CustomerResponse authoriseAmountBlock(AuthoriseAmtblkRequest request) {
        return post("/api/v1/AuthoriseAmtBlock", request, "authorizing an amount block");
    }

    private CustomerResponse post(String uri, Object request, String operation) {
        return webClient.post()
                .uri(uri)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(rawResponse -> log.info("Raw response for {}: {}", operation, rawResponse))
                .map(rawResponse -> readResponse(rawResponse, operation))
                .doOnError(ex -> log.error("{} failed: {}", operation, ex.getMessage()))
                .block();
    }

    private CustomerResponse readResponse(String rawResponse, String operation) {
        try {
            return objectMapper.readValue(rawResponse, CustomerResponse.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to deserialize raw response for " + operation, exception);
        }
    }

}
