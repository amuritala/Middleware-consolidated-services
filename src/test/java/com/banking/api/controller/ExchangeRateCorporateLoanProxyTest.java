package com.banking.api.controller;

import com.banking.api.service.CorporateDepositService;
import com.banking.api.service.ExchangeRateService;
import com.banking.api.service.FlexLoanService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExchangeRateCorporateLoanProxyTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final LinkedBlockingQueue<DownstreamRequest> received = new LinkedBlockingQueue<>();
    private HttpServer server;
    private MockMvc exchangeMvc;
    private MockMvc depositMvc;
    private MockMvc loanMvc;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            received.add(new DownstreamRequest(exchange.getRequestURI().getPath(),
                    new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
            byte[] response = "{\"fcubsbody\":{\"result\":\"ok\"}}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        WebClient client = WebClient.builder()
                .baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
                .defaultHeader("Content-Type", "application/json")
                .build();
        exchangeMvc = MockMvcBuilders.standaloneSetup(
                new ExchangeRateController(new ExchangeRateService(client))).build();
        depositMvc = MockMvcBuilders.standaloneSetup(
                new CorporateDepositController(new CorporateDepositService(client))).build();
        loanMvc = MockMvcBuilders.standaloneSetup(
                new FlexLoanController(new FlexLoanService(client))).build();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsExchangeRateQuery() throws Exception {
        String request = "{\"brncd\":\"100\",\"ccy1\":\"USD\",\"ccy2\":\"SLL\"}";
        exchangeMvc.perform(post("/api/service/exchangerate")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"fcubsbody\":{\"result\":\"ok\"}}"));
        DownstreamRequest downstream = received.poll(2, TimeUnit.SECONDS);
        assertEquals("/api/v1/exchangerate", downstream.path());
        assertEquals(mapper.readTree(request), mapper.readTree(downstream.body()));
    }

    @Test
    void forwardsCorporateDepositOperations() throws Exception {
        String book = "{\"brncde\":\"100\",\"prodcd\":\"CD01\",\"customernum\":\"C1\",\"currency\":\"SLL\",\"amount\":1000}";
        depositMvc.perform(post("/api/service/bookCorpDeposit")
                        .contentType(MediaType.APPLICATION_JSON).content(book))
                .andExpect(status().isOk());
        assertEquals("/api/v1/bookCorpDeposit", received.poll(2, TimeUnit.SECONDS).path());

        String query = "{\"contrefno\":\"REF1\",\"ldcontrefno\":\"LD1\"}";
        depositMvc.perform(post("/api/service/queryCorpDeposit")
                        .contentType(MediaType.APPLICATION_JSON).content(query))
                .andExpect(status().isOk());
        assertEquals("/api/v1/queryCorpDeposit", received.poll(2, TimeUnit.SECONDS).path());

        depositMvc.perform(post("/api/service/modifyCorpDeposit")
                        .contentType(MediaType.APPLICATION_JSON).content(book))
                .andExpect(status().isOk());
        assertEquals("/api/v1/modifyCorpDeposit", received.poll(2, TimeUnit.SECONDS).path());
    }

    @Test
    void forwardsFlexLoanOperations() throws Exception {
        String book = "{\"accno\":\"A1\",\"brn\":\"100\",\"prod\":\"LN01\",\"custid\":\"C1\",\"ccy\":\"SLL\",\"amtfinanced\":5000}";
        loanMvc.perform(post("/api/service/bookloan")
                        .contentType(MediaType.APPLICATION_JSON).content(book))
                .andExpect(status().isOk());
        assertEquals("/api/v1/bookloan", received.poll(2, TimeUnit.SECONDS).path());

        String query = "{\"accno\":\"A1\",\"brn\":\"100\",\"userrefno\":\"U1\"}";
        loanMvc.perform(post("/api/service/queryLoan")
                        .contentType(MediaType.APPLICATION_JSON).content(query))
                .andExpect(status().isOk());
        assertEquals("/api/v1/queryLoan", received.poll(2, TimeUnit.SECONDS).path());

        loanMvc.perform(post("/api/service/modifyLoan")
                        .contentType(MediaType.APPLICATION_JSON).content(book))
                .andExpect(status().isOk());
        assertEquals("/api/v1/modifyLoan", received.poll(2, TimeUnit.SECONDS).path());
    }

    private record DownstreamRequest(String path, String body) {}
}
