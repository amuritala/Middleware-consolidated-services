package com.banking.api.controller;

import com.banking.api.dto.QueryCurrencyExchangeRequest;
import com.banking.api.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/service")
@RequiredArgsConstructor
@SecurityRequirement(name = "keycloak")
public class ExchangeRateController {
    private final ExchangeRateService service;

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_QUERY_EXCHANGE_RATE')")
    @PostMapping(value = "/exchangerate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> queryExchangeRate(@RequestBody QueryCurrencyExchangeRequest request) {
        return ResponseEntity.ok(service.queryExchangeRate(request));
    }
}
