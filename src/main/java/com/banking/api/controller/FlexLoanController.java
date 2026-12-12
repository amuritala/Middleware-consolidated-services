package com.banking.api.controller;

import com.banking.api.dto.LoanQueryRequest;
import com.banking.api.dto.LoanRequest;
import com.banking.api.service.FlexLoanService;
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
public class FlexLoanController {
    private final FlexLoanService service;

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_BOOK_LOAN')")
    @PostMapping(value = "/bookLoan", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> bookLoan(@RequestBody LoanRequest request) {
        return ResponseEntity.ok(service.bookLoan(request));
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_QUERY_LOAN')")
    @PostMapping(value = "/queryLoan", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> queryLoan(@RequestBody LoanQueryRequest request) {
        return ResponseEntity.ok(service.queryLoan(request));
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_MODIFY_LOAN')")
    @PostMapping(value = "/modifyLoan", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> modifyLoan(@RequestBody LoanRequest request) {
        return ResponseEntity.ok(service.modifyLoan(request));
    }
}
