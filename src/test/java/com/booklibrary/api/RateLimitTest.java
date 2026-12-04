package com.booklibrary.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "booklibrary.rate-limit.requests-per-minute=3")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RateLimitTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "READER")
    void requestsOverTheLimitShouldGet429() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/api/books").with(request -> {
                request.setRemoteAddr("10.0.0.1");
                return request;
            })).andExpect(status().isOk());
        }

        mockMvc.perform(get("/api/books").with(request -> {
                    request.setRemoteAddr("10.0.0.1");
                    return request;
                }))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "60"));

        // Another client is not affected.
        mockMvc.perform(get("/api/books").with(request -> {
            request.setRemoteAddr("10.0.0.2");
            return request;
        })).andExpect(status().isOk());
    }

    @Test
    void actuatorShouldNotBeRateLimited() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
        }
    }
}
