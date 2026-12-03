package com.pulseforge.infrastructure.delivery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pulseforge.infrastructure.persistence.repository.SpringDataWorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Workout REST API End-to-End Integration Tests")
class WorkoutApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataWorkoutRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("should execute full lifecycle: create, get, list, update, and delete workout")
    void shouldExecuteFullWorkoutLifecycle() throws Exception {
        String createPayload = """
                {
                  "name": "Push A — Peito e Tríceps",
                  "description": "Progressão linear",
                  "sets": [
                    { "exerciseName": "Supino Reto", "repetitions": 10, "weightKg": 90.0, "restSeconds": 120 },
                    { "exerciseName": "Tríceps Corda", "repetitions": 12, "weightKg": 25.0, "restSeconds": 60 }
                  ]
                }
                """;

        // 1. CREATE
        MvcResult createResult = mockMvc.perform(post("/api/v1/workouts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Push A — Peito e Tríceps"))
                .andExpect(jsonPath("$.totalVolumeKg").value(1200.0))
                .andExpect(jsonPath("$.totalRestSeconds").value(180))
                .andExpect(jsonPath("$.sets[0].estimatedOneRepMaxKg").value(120.0))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String id = createdJson.get("id").asText();

        // 2. GET BY ID
        mockMvc.perform(get("/api/v1/workouts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sets", hasSize(2)))
                .andExpect(jsonPath("$.sets[0].exerciseName").value("Supino Reto"))
                .andExpect(jsonPath("$.sets[1].exerciseName").value("Tríceps Corda"));

        // 3. LIST PAGINATED
        mockMvc.perform(get("/api/v1/workouts").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1));

        // 4. UPDATE
        String updatePayload = """
                {
                  "name": "Push A — Semana 2",
                  "description": "Aumento de carga",
                  "sets": [
                    { "exerciseName": "Supino Reto", "repetitions": 8, "weightKg": 95.0, "restSeconds": 150 }
                  ]
                }
                """;

        mockMvc.perform(put("/api/v1/workouts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Push A — Semana 2"))
                .andExpect(jsonPath("$.sets", hasSize(1)))
                .andExpect(jsonPath("$.totalVolumeKg").value(760.0));

        // 5. DELETE
        mockMvc.perform(delete("/api/v1/workouts/{id}", id))
                .andExpect(status().isNoContent());

        // 6. VERIFY 404 PROBLEM DETAIL AFTER DELETE
        mockMvc.perform(get("/api/v1/workouts/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    @DisplayName("should return RFC 7807 ProblemDetail 400 on invalid request payload")
    void shouldReturnProblemDetailOnValidationFailure() throws Exception {
        String invalidPayload = """
                {
                  "name": "",
                  "sets": [
                    { "exerciseName": "Supino", "repetitions": 0, "weightKg": -5.0, "restSeconds": 60 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/workouts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors['sets[0].repetitions']").exists())
                .andExpect(jsonPath("$.errors['sets[0].weightKg']").exists());
    }

    @Test
    @DisplayName("should return RFC 7807 ProblemDetail 422 on domain pagination rule violation")
    void shouldReturnUnprocessableEntityOnInvalidPagination() throws Exception {
        mockMvc.perform(get("/api/v1/workouts").param("page", "0").param("size", "500"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Domain Rule Violation"));
    }

    @Test
    @DisplayName("should return 404 ProblemDetail when deleting non-existent workout")
    void shouldReturnNotFoundWhenDeletingMissingWorkout() throws Exception {
        mockMvc.perform(delete("/api/v1/workouts/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
