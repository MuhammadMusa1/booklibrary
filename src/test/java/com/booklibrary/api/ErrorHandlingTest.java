package com.booklibrary.api;

import com.booklibrary.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    @WithMockUser(roles = "READER")
    void unexpectedErrorShouldNotLeakInternalMessage() throws Exception {
        when(bookService.findById(any(UUID.class)))
                .thenThrow(new IllegalStateException("jdbc:postgresql://db-internal:5432 password=secret"));

        mockMvc.perform(get("/api/books/{id}", UUID.randomUUID()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Internal Server Error"))
                .andExpect(content().string(not(containsString("secret"))))
                .andExpect(content().string(not(containsString("db-internal"))));
    }

    @Test
    @WithMockUser(roles = "READER")
    void illegalArgumentShouldBeServerErrorNotBadRequest() throws Exception {
        when(bookService.findById(any(UUID.class))).thenThrow(new IllegalArgumentException("internal bug"));

        mockMvc.perform(get("/api/books/{id}", UUID.randomUUID()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("internal bug"))));
    }
}
