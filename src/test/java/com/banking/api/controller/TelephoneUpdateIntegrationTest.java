package com.banking.api.controller;

import com.banking.api.service.AccountClassService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TelephoneUpdateIntegrationTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final LinkedBlockingQueue<DownstreamRequest> received = new LinkedBlockingQueue<>();
    private HttpServer server;
    private MockMvc mvc;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            received.add(new DownstreamRequest(exchange.getRequestURI().getPath(),
                    new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
            byte[] response = "Telephone Number  updated successfully".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        WebClient client = WebClient.builder()
                .baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
                .defaultHeader("Content-Type", "application/json")
                .build();
        mvc = MockMvcBuilders.standaloneSetup(new AccountClassController(new AccountClassService(client))).build();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsExactRequestAndPlainTextResponse() throws Exception {
        String request = "{\"customer_no\":\"123\",\"telephone\":\"5551234\"}";
        mvc.perform(post("/api/service/account-class/updateTelephone")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Telephone Number  updated successfully"));
        DownstreamRequest downstream = received.poll(2, TimeUnit.SECONDS);
        assertNotNull(downstream);
        assertEquals("/api/v1/accountclass/updateTelephone", downstream.path());
        assertEquals(mapper.readTree(request), mapper.readTree(downstream.body()));
    }

    private record DownstreamRequest(String path, String body) { }
}
