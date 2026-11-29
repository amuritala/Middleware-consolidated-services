package com.banking.api.controller;

import com.banking.api.config.SecurityConfig;
import com.banking.api.service.AccountClassService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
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

@WebMvcTest(AccountClassController.class)
@Import(SecurityConfig.class)
class TelephoneUpdateSecurityTest {
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private AccountClassService service;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void requiresBothRoles() throws Exception {
        var client = new SimpleGrantedAuthority("ROLE_CLIENT");
        var operation = new SimpleGrantedAuthority("ROLE_UPDATE_PHONE_NUMBER");
        String path = "/api/service/account-class/updateTelephone";
        mvc.perform(post(path).contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post(path).with(jwt().authorities(client)).contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(post(path).with(jwt().authorities(operation)).contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
        when(service.updateTelephone(any())).thenReturn(ResponseEntity.ok("updated"));
        mvc.perform(post(path).with(jwt().authorities(client, operation))
                        .contentType("application/json").content("{}"))
                .andExpect(status().isOk());
    }
}
