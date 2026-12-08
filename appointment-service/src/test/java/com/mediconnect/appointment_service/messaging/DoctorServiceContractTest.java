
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

        System.out.println("=== Doctor Service Contract Test ===");
        System.out.println("Sending GET request to API Gateway...");
        System.out.println("URL: http://localhost:8083/api/doctors");

        JsonNode doctors = restClient
                .get()
                .uri("/api/doctors")
                .retrieve()
                .body(JsonNode.class);

        System.out.println("Response received successfully!");

        assertNotNull(doctors);
        assertTrue(doctors.isArray());

        System.out.println("Response is a JSON array.");
        System.out.println("Number of doctors: " + doctors.size());

        for (JsonNode doctor : doctors) {

            System.out.println("\nChecking doctor: " + doctor);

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

            System.out.println("Doctor ID: " + doctor.get("id"));
            System.out.println("Doctor name: " + doctor.get("name"));
            System.out.println("All contract checks passed for this doctor!");
        }

        System.out.println("\n=== CONTRACT TEST PASSED ===");
    }
}
