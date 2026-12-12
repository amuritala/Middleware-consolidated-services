package com.banking.api.controller;

import com.banking.api.dto.CorporateDepositRequest;
import com.banking.api.dto.QueryCorpDepositRequest;
import com.banking.api.service.CorporateDepositService;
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
public class CorporateDepositController {
    private final CorporateDepositService service;

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_BOOK_CORP_DEPOSIT')")
    @PostMapping(value = "/bookCorpDeposit", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> bookCorpDeposit(@RequestBody CorporateDepositRequest request) {
        return ResponseEntity.ok(service.bookCorpDeposit(request));
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_QUERY_CORP_DEPOSIT')")
    @PostMapping(value = "/queryCorpDeposit", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> queryCorpDeposit(@RequestBody QueryCorpDepositRequest request) {
        return ResponseEntity.ok(service.queryCorpDeposit(request));
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_MODIFY_CORP_DEPOSIT')")
    @PostMapping(value = "/modifyCorpDeposit", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> modifyCorpDeposit(@RequestBody CorporateDepositRequest request) {
        return ResponseEntity.ok(service.modifyCorpDeposit(request));
    }
}
