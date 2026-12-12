package com.banking.api.controller;

import com.banking.api.dto.*;
import com.banking.api.service.AccountClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service/account-class")
@RequiredArgsConstructor
@SecurityRequirement(name = "keycloak")
@PreAuthorize("hasAuthority('ROLE_CLIENT')")
public class AccountClassController {

    private final AccountClassService accountClassService;

    @PreAuthorize("hasAuthority('ROLE_VIEW_ACCOUNT_CLASS_DATA')")
    @GetMapping("/locations")
    public ResponseEntity<List<Location>> getAllLocations() {
        return ResponseEntity.ok(accountClassService.getAllLocations());
    }

    @PreAuthorize("hasAuthority('ROLE_VIEW_ACCOUNT_CLASS_DATA')")
    @GetMapping("/customer-categories")
    public ResponseEntity<List<CustomerCategory>> getAllCustomerCategories() {
        return ResponseEntity.ok(accountClassService.getAllCustomerCategories());
    }

    @PreAuthorize("hasAuthority('ROLE_VIEW_ACCOUNT_CLASS_DATA')")
    @GetMapping("/classes")
    public ResponseEntity<List<AccountClass>> getAllAccountClasses() {
        return ResponseEntity.ok(accountClassService.getAllAccountClasses());
    }

    @PreAuthorize("hasAuthority('ROLE_VIEW_CUSTOMER_NIN')")
    @Operation(summary = "Look up a NIN",
            description = "Returns all matching customers as an array; an empty array means no matches.")
    @PostMapping("/nin")
    public ResponseEntity<NinResponse> ninDetails(@RequestBody NinRequest request) {
        return ResponseEntity.ok(accountClassService.nin(request));
    }


    @PreAuthorize("hasAuthority('ROLE_UPDATE_NIN')")
    @PostMapping("/updateNin")
    public ResponseEntity<NinUpdateResponse> ninDetails(@RequestBody UpdateNinRequest request) {
        return ResponseEntity.ok(accountClassService.updatenin(request));
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_UPDATE_PHONE_NUMBER')")
    @PostMapping("/updateTelephone")
    public ResponseEntity<String> updateTelephone(@RequestBody TelephoneUpdateRequest request) {
        return accountClassService.updateTelephone(request);
    }

    @PreAuthorize("hasAuthority('ROLE_CLIENT') and hasAuthority('ROLE_INSERT_MANDATE')")
    @PostMapping("/InsertMandate")
    public ResponseEntity<String> insertMandate(@RequestBody CustomerSignatureRequest request) {
        return accountClassService.insertMandate(request);
    }

    @PreAuthorize("hasAuthority('ROLE_VIEW_ACCOUNT_CLASS_DATA')")
    @GetMapping("/branches")
    public ResponseEntity<List<Branch>> getAllBranches() {
        return ResponseEntity.ok(accountClassService.getAllBranches());
    }
}
