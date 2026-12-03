package com.pulseforge.infrastructure.delivery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Stateless JWT Authentication & Multi-Tenant Isolation Tests")
class AuthAndMultiTenancyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("should reject unauthenticated requests to protected endpoints with 401 ProblemDetail")
    void shouldRejectUnauthenticatedRequestsWithProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/workouts"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    @DisplayName("should support 1-click Demo Login and real HS256 Bearer token verification")
    void shouldSupportOneClickDemoLogin() throws Exception {
        MvcResult demoResult = mockMvc.perform(post("/api/v1/auth/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("demo@pulseforge.dev"))
                .andReturn();

        String demoToken = objectMapper.readTree(demoResult.getResponse().getContentAsString())
                .get("accessToken").asText();

        mockMvc.perform(get("/api/v1/workouts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + demoToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("should enforce strict multi-tenant isolation between two registered athletes")
    void shouldIsolateWorkoutsBetweenAthletes() throws Exception {
        String emailA = "athlete.a." + UUID.randomUUID() + "@pulseforge.dev";
        String emailB = "athlete.b." + UUID.randomUUID() + "@pulseforge.dev";

        String tokenA = registerAndGetToken("Athlete A", emailA, "secret123");
        String tokenB = registerAndGetToken("Athlete B", emailB, "secret123");

        // Athlete A creates a private workout
        String workoutPayload = """
                {
                  "name": "Athlete A Secret Routine",
                  "sets": [
                    { "exerciseName": "Deadlift", "repetitions": 5, "weightKg": 160.0, "restSeconds": 180 }
                  ]
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/v1/workouts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(workoutPayload))
                .andExpect(status().isCreated())
                .andReturn();

        String workoutId = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("id").asText();

        // Athlete B lists workouts -> sees 0 items
        mockMvc.perform(get("/api/v1/workouts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));

        // Athlete B tries to fetch Athlete A's workout by ID -> 404 Not Found
        mockMvc.perform(get("/api/v1/workouts/{id}", workoutId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Athlete A can log in via /api/v1/auth/login and access their workout
        String loginPayload = """
                { "email": "%s", "password": "secret123" }
                """.formatted(emailA);

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andReturn();

        String freshTokenA = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("accessToken").asText();

        mockMvc.perform(get("/api/v1/workouts/{id}", workoutId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + freshTokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Athlete A Secret Routine"));
    }

    private String registerAndGetToken(String name, String email, String password) throws Exception {
        String payload = """
                {
                  "name": "%s",
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(name, email, password);

        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("accessToken").asText();
    }
}
