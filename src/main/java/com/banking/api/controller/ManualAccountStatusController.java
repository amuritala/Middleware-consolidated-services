package com.banking.api.controller;

import com.banking.api.dto.ManualStatusChangeRequest;
import com.banking.api.dto.QueryManualStatusChangeRequest;
import com.banking.api.service.ManualAccountStatusService;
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
public class ManualAccountStatusController {
    private final ManualAccountStatusService service;

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_CREATE_ACCOUNT_STATUS')")
    @PostMapping(value = "/createStatusChange", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> create(@RequestBody ManualStatusChangeRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_QUERY_ACCOUNT_STATUS')")
    @PostMapping(value = "/queryStatusChange", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> query(@RequestBody QueryManualStatusChangeRequest request) {
        return ResponseEntity.ok(service.query(request));
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_MODIFY_ACCOUNT_STATUS')")
    @PostMapping(value = "/modifyStatusChange", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> modify(@RequestBody ManualStatusChangeRequest request) {
        return ResponseEntity.ok(service.modify(request));
    }
}
