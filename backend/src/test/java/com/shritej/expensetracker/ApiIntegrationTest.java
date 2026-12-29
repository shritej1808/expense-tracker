package com.shritej.expensetracker;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    static final String BODY = "{\"body\":\"Rs.750.00 Dr. to A/c XX4321 on 12-01-26 by UPI/123456789012/Uber. Avl Bal Rs.8,250.00 -Bank of Baroda\",\"source\":\"TEST\"}";

    @Test
    void requiresAuth() throws Exception {
        mvc.perform(get("/api/summary")).andExpect(status().isUnauthorized());
    }

    @Test
    void ingestsOnceAndDeduplicates() throws Exception {
        mvc.perform(post("/api/ingest/alert").header("X-Ingest-Token", "tok").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.category").value("Transport"));
        mvc.perform(post("/api/ingest/alert").header("X-Ingest-Token", "tok").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
        mvc.perform(get("/api/summary").param("month", "2026-01").with(httpBasic("admin", "testpass")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.count").value(1)).andExpect(jsonPath("$.spent").value(750.00));
    }
}
