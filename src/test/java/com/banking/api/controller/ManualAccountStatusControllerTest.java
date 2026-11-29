package com.banking.api.controller;

import com.banking.api.service.ManualAccountStatusService;
import com.fasterxml.jackson.databind.JsonNode;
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

class ManualAccountStatusControllerTest {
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
            byte[] response = "{\"fcubsbody\":{\"result\":\"ok\",\"extra\":42}}"
                    .getBytes(StandardCharsets.UTF_8);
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
        mvc = MockMvcBuilders.standaloneSetup(
                new ManualAccountStatusController(new ManualAccountStatusService(client))).build();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsAllCreateAndModifyFieldsAndPreservesResponse() throws Exception {
        String request = """
                {"custacno":"123","branch":"101","since":"2026-10-14",
                 "seqno":12345678901234567890.25,"newstat":"N","acstatndr1":"Y",
                 "acstatnocr":"N","acstatfrozen":"Y","acstatdepost":"N",
                 "acstatchgauto":"Y","dormant":"N","fromstatus":"A","nodr":"Y",
                 "acstatncr":"N","acstatfrzn":"Y","acstatdepst":"N"}
                """;
        for (String operation : new String[]{"createStatusChange", "modifyStatusChange"}) {
            mvc.perform(post("/api/service/" + operation).contentType(MediaType.APPLICATION_JSON).content(request))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(content().json("{\"fcubsbody\":{\"result\":\"ok\",\"extra\":42}}"));

            DownstreamRequest downstream = received.poll(2, TimeUnit.SECONDS);
            assertEquals("/api/v1/" + operation, downstream.path());
            assertEquals(mapper.readTree(request), mapper.readTree(downstream.body()));
        }
    }

    @Test
    void forwardsQueryFields() throws Exception {
        String request = """
                {"custacno":"123","branch":"101","since":"2026-10-14T11:30:00Z","seqno":2}
                """;
        mvc.perform(post("/api/service/queryStatusChange").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk());

        DownstreamRequest downstream = received.poll(2, TimeUnit.SECONDS);
        assertEquals("/api/v1/queryStatusChange", downstream.path());
        JsonNode actual = mapper.readTree(downstream.body());
        assertEquals(mapper.readTree(request), actual);
    }

    private record DownstreamRequest(String path, String body) { }
}
