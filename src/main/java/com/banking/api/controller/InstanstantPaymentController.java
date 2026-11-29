package com.banking.api.controller;


import com.banking.api.dto.MsIsDnRequest;
import com.banking.api.service.InstantantPaymentService;
import com.banking.api.service.NotificationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/service/instantpayment")
@RequiredArgsConstructor
@SecurityRequirement(name = "keycloak")
public class InstanstantPaymentController {

    private final InstantantPaymentService instantantPaymentService;


    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_SEND_TRANSFER')")
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestBody Map<String, Object> request) {
        return instantantPaymentService.sendPayment(request);
    }

    //@PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_SEND_MSISDN')")
    @PostMapping("/msisdn")
    public ResponseEntity<String> requestmsisdn(@RequestBody MsIsDnRequest request) {
        return instantantPaymentService.sendMiisdn(request);
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_SEND_INDIVIDUAL')")
    @PostMapping("/register_individual")
    public ResponseEntity<String> registerinv(@RequestBody Map<String, Object> request) {
        return instantantPaymentService.registerInv(request);
    }


    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_SEND_CORPORATE')")
    @PostMapping("/register_corporate")
    public ResponseEntity<String> registercorp(@RequestBody Map<String, Object> request) {
        return instantantPaymentService.registerCorp(request);
    }



}
