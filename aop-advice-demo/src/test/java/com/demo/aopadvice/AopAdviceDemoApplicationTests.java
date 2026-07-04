package com.demo.aopadvice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AopAdviceDemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetUserSuccess() throws Exception {
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User retrieved successfully")))
                .andExpect(jsonPath("$.data.name", is("Alice Johnson")))
                .andExpect(jsonPath("$.data.email", is("alice@example.com")));
    }

    @Test
    void testGetUserNotFound() throws Exception {
        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("User Not Found")))
                .andExpect(jsonPath("$.message", is("User not found with ID: 999")));
    }

    @Test
    void testCreateUserValidationFail() throws Exception {
        String invalidUserJson = "{\"name\":\"\",\"email\":\"invalid-email\",\"age\":12}";

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidUserJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                .andExpect(jsonPath("$.details", hasKey("name")))
                .andExpect(jsonPath("$.details", hasKey("email")))
                .andExpect(jsonPath("$.details", hasKey("age")));
    }

    @Test
    void testSlowEndpointAopPerformance() throws Exception {
        long start = System.currentTimeMillis();

        mockMvc.perform(get("/api/users/1/slow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User retrieved successfully (slow endpoint)")));

        long elapsed = System.currentTimeMillis() - start;
        // Verify the slow logic ran (should take at least 800ms)
        org.junit.jupiter.api.Assertions.assertTrue(elapsed >= 800, 
                "Expected execution to take at least 800ms, but was " + elapsed + "ms");
    }
}
