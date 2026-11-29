package com.psychplatform.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/**
 * End-to-end through the real app: Flyway seed user → BCrypt check → real JWT → protected endpoint.
 * Nothing is mocked, so this catches wiring mistakes that the slice tests can't.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void seededPsychologistCanLogInAndCallMe() throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "ana@clinic.test", "password": "ana-dev-password"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.accessToken");

        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@clinic.test"))
                .andExpect(jsonPath("$.role").value("PSYCHOLOGIST"));
    }

    @Test
    void tamperedTokenIsRejectedWithProblemJson() throws Exception {
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer not.a.valid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("A valid access token is required"));
    }

    @Test
    void realPsychologistTokenOpensTheDashboard() throws Exception {
        mvc.perform(get("/api/v1/psychologist/dashboard").header("Authorization", "Bearer " + loginAsAna()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ana Ribeiro"));
    }

    @Test
    void newPatientCanRegisterButCannotOpenPsychologistDashboard() throws Exception {
        String email = "patient-" + System.nanoTime() + "@example.test"; // unique: the test DB is shared
        String body = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName": "Rita Costa", "email": "%s", "password": "a-long-password"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.accessToken");

        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.role").value("PATIENT"));
        mvc.perform(get("/api/v1/psychologist/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        // Same email again (different case) → 409
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName": "Someone Else", "email": "%s", "password": "a-long-password"}
                                """.formatted(email.toUpperCase())))
                .andExpect(status().isConflict());
    }

    private String loginAsAna() throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "ana@clinic.test", "password": "ana-dev-password"}
                                """))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }
}
