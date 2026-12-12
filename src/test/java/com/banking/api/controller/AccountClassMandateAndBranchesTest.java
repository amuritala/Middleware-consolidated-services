package com.banking.api.controller;

import com.banking.api.dto.Branch;
import com.banking.api.service.AccountClassService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AccountClassMandateAndBranchesTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final LinkedBlockingQueue<DownstreamRequest> received = new LinkedBlockingQueue<>();
    private HttpServer server;
    private MockMvc mvc;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            received.add(new DownstreamRequest(path, body));
            byte[] response = path.endsWith("/branches")
                    ? "[{\"branch_code\":\"100\",\"branch_name\":\"Head Office\"}]".getBytes(StandardCharsets.UTF_8)
                    : "{\"status\":\"SUCCESS\",\"cifSigId\":\"SIG1\"}".getBytes(StandardCharsets.UTF_8);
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
        mvc = MockMvcBuilders.standaloneSetup(new AccountClassController(new AccountClassService(client))).build();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsInsertMandate() throws Exception {
        String request = """
                {"cifId":"CIF1","branch":"100","cifSigName":"Primary",
                 "signatures":[{"specimenSeqNo":1,"sigText":"abc","fileType":"PNG"}],
                 "accounts":[{"branch":"100","accNo":"001","sigType":"S"}]}
                """;
        mvc.perform(post("/api/service/account-class/InsertMandate")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"status\":\"SUCCESS\",\"cifSigId\":\"SIG1\"}"));
        DownstreamRequest downstream = received.poll(2, TimeUnit.SECONDS);
        assertNotNull(downstream);
        assertEquals("/api/v1/accountclass/InsertMandate", downstream.path());
        assertEquals(mapper.readTree(request), mapper.readTree(downstream.body()));
    }

    @Test
    void returnsBranchesFromDownstream() throws Exception {
        MvcResult result = mvc.perform(get("/api/service/account-class/branches"))
                .andExpect(status().isOk())
                .andReturn();
        Branch[] branches = mapper.readValue(result.getResponse().getContentAsString(), Branch[].class);
        assertEquals(1, branches.length);
        assertEquals("100", branches[0].getBranchCode());
        assertEquals("Head Office", branches[0].getBranchName());
        DownstreamRequest downstream = received.poll(2, TimeUnit.SECONDS);
        assertNotNull(downstream);
        assertEquals("/api/v1/accountclass/branches", downstream.path());
    }

    private record DownstreamRequest(String path, String body) { }
}
