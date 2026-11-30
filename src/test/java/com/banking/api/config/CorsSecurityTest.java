package com.banking.api.config;

import com.banking.api.controller.AccountClassController;
import com.banking.api.service.AccountClassService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountClassController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "APP_CORS_ALLOWED_ORIGINS=https://sandbox.skybanksl.com, http://10.1.12.20")
class CorsSecurityTest {
    private static final String PATH = "/api/service/account-class/updateTelephone";

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private AccountClassService service;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void allowsConfiguredOriginsForPreflightAndAuthorizedPost() throws Exception {
        for (String origin : new String[]{"https://sandbox.skybanksl.com", "http://10.1.12.20"}) {
            mvc.perform(options(PATH).header("Origin", origin)
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "authorization,content-type"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", origin));
        }
        when(service.updateTelephone(any())).thenReturn(ResponseEntity.ok("updated"));
        mvc.perform(post(PATH)
                        .header("Origin", "https://sandbox.skybanksl.com")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENT"),
                                new SimpleGrantedAuthority("ROLE_UPDATE_PHONE_NUMBER")))
                        .contentType("application/json").content("{}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://sandbox.skybanksl.com"));
    }

    @Test
    void rejectsUntrustedOriginAndStillEnforcesAuthorization() throws Exception {
        mvc.perform(options(PATH).header("Origin", "https://untrusted.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
        mvc.perform(post(PATH).header("Origin", "https://sandbox.skybanksl.com")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENT")))
                        .contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }
}
