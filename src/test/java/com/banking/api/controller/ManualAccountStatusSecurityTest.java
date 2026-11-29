package com.banking.api.controller;

import com.banking.api.config.SecurityConfig;
import com.banking.api.service.ManualAccountStatusService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ManualAccountStatusController.class)
@Import(SecurityConfig.class)
class ManualAccountStatusSecurityTest {
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private ManualAccountStatusService service;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void requiresBothRolesForEveryOperation() throws Exception {
        var client = new SimpleGrantedAuthority("ROLE_CLIENT");
        var operation = new SimpleGrantedAuthority("ROLE_CHANGE_ACCOUNT_STATUS");
        for (String endpoint : new String[]{"createStatusChange", "queryStatusChange", "modifyStatusChange"}) {
            String path = "/api/service/" + endpoint;
            mvc.perform(post(path).contentType("application/json").content("{}"))
                    .andExpect(status().isUnauthorized());
            mvc.perform(post(path).with(jwt().authorities(client)).contentType("application/json").content("{}"))
                    .andExpect(status().isForbidden());
            mvc.perform(post(path).with(jwt().authorities(operation)).contentType("application/json").content("{}"))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(service);
        when(service.create(any())).thenReturn("{}");
        when(service.query(any())).thenReturn("{}");
        when(service.modify(any())).thenReturn("{}");
        for (String endpoint : new String[]{"createStatusChange", "queryStatusChange", "modifyStatusChange"}) {
            mvc.perform(post("/api/service/" + endpoint).with(jwt().authorities(client, operation))
                            .contentType("application/json").content("{}"))
                    .andExpect(status().isOk());
        }
    }
}
