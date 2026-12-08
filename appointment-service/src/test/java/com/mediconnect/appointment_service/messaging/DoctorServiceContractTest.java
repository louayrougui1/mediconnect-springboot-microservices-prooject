package com.mediconnect.appointment_service.messaging;

import tools.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

class DoctorServiceContractTest {

    private final RestClient restClient =
            RestClient.create("http://localhost:8083");

    @Test
    void shouldGetAllDoctorsMatchingExpectedContract() {

        JsonNode doctors = restClient
                .get()
                .uri("/api/doctors")
                .retrieve()
                .body(JsonNode.class);

        // Response must be a JSON array
        assertNotNull(doctors);
        assertTrue(doctors.isArray());

        // Verify the structure of each doctor
        for (JsonNode doctor : doctors) {

            assertTrue(doctor.hasNonNull("id"));
            assertTrue(doctor.get("id").isNumber());

            assertTrue(doctor.hasNonNull("userId"));
            assertTrue(doctor.get("userId").isNumber());

            assertTrue(doctor.hasNonNull("name"));
            assertTrue(doctor.get("name").isTextual());

            assertTrue(doctor.hasNonNull("specialty"));
            assertTrue(doctor.get("specialty").isTextual());

            assertTrue(doctor.has("email"));
            assertTrue(doctor.has("phone"));
            assertTrue(doctor.has("bio"));
            assertTrue(doctor.has("consultationFee"));
        }
    }
}
