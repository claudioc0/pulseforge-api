package com.pulseforge.infrastructure.delivery;

import com.pulseforge.core.domain.Equipment;
import com.pulseforge.core.domain.MuscleGroup;
import com.pulseforge.infrastructure.persistence.entity.ExerciseEntity;
import com.pulseforge.infrastructure.persistence.repository.SpringDataExerciseRepository;
import com.pulseforge.infrastructure.persistence.repository.SpringDataWorkoutSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Exercises, Sessions & Progress Analytics Integration Tests")
class SessionsAndAnalyticsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataExerciseRepository exerciseRepository;

    @Autowired
    private SpringDataWorkoutSessionRepository sessionRepository;

    @BeforeEach
    void setUp() {
        sessionRepository.deleteAll();
        exerciseRepository.deleteAll();
    }

    @Test
    @DisplayName("should filter exercise catalog by muscle group")
    void shouldFilterExercisesByMuscleGroup() throws Exception {
        exerciseRepository.save(new ExerciseEntity(UUID.randomUUID(), "Supino Reto", MuscleGroup.CHEST, Equipment.BARBELL));
        exerciseRepository.save(new ExerciseEntity(UUID.randomUUID(), "Agachamento Livre", MuscleGroup.LEGS, Equipment.BARBELL));

        mockMvc.perform(get("/api/v1/exercises").param("muscleGroup", "CHEST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Supino Reto"))
                .andExpect(jsonPath("$[0].equipment").value("BARBELL"));
    }

    @Test
    @DisplayName("should log workout sessions, detect PRs, and reflect metrics in analytics summary")
    void shouldLogSessionsDetectPrsAndComputeAnalytics() throws Exception {
        String firstSession = """
                {
                  "workoutName": "Legs Heavy",
                  "durationSeconds": 2100,
                  "sets": [
                    { "exerciseName": "Agachamento Livre", "repetitions": 5, "weightKg": 100.0, "restSeconds": 180 }
                  ]
                }
                """;

        // First session establishes baseline PR
        mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstSession))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalVolumeKg").value(500.0))
                .andExpect(jsonPath("$.personalRecords", hasSize(1)))
                .andExpect(jsonPath("$.personalRecords[0].previousOneRepMaxKg").value(0.0));

        // Second session with heavier weight breaks PR
        String secondSession = """
                {
                  "workoutName": "Legs Heavy Week 2",
                  "durationSeconds": 2200,
                  "sets": [
                    { "exerciseName": "Agachamento Livre", "repetitions": 5, "weightKg": 110.0, "restSeconds": 180 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondSession))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.personalRecords", hasSize(1)))
                .andExpect(jsonPath("$.personalRecords[0].improvementKg", greaterThan(10.0)));

        // Analytics summary reflects both sessions, streak >= 1, volume 1050 kg, and leaderboard
        mockMvc.perform(get("/api/v1/analytics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSessionsCompleted").value(2))
                .andExpect(jsonPath("$.currentStreakDays").value(1))
                .andExpect(jsonPath("$.lastSevenDaysVolumeKg").value(1050.0))
                .andExpect(jsonPath("$.leaderboard[0].exerciseName").value("Agachamento Livre"));
    }
}
