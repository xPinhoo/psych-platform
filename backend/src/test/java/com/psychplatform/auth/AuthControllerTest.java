package com.psychplatform.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.psychplatform.config.SecurityConfig;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class) // load our real security rules, not Spring Boot's defaults
class AuthControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    AuthService authService;

    @Test
    void login_withValidCredentials_returnsToken() throws Exception {
        when(authService.login(any())).thenReturn(
                new TokenResponse("the.jwt.token", Instant.parse("2026-01-01T10:00:00Z")));

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "ana@clinic.test", "password": "secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("the.jwt.token"));
    }

    @Test
    void login_withBadCredentials_returns401Problem() throws Exception {
        when(authService.login(any())).thenThrow(new InvalidCredentialsException());

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "ana@clinic.test", "password": "wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    @Test
    void login_withBlankFields_returns400() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "", "password": ""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void me_withToken_returnsClaims() throws Exception {
        mvc.perform(get("/api/v1/auth/me")
                        .with(jwt().jwt(j -> j
                                .subject("7")
                                .claim("email", "ana@clinic.test")
                                .claim("role", "PSYCHOLOGIST"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.email").value("ana@clinic.test"))
                .andExpect(jsonPath("$.role").value("PSYCHOLOGIST"));
    }

    @Test
    void me_withoutToken_returns401() throws Exception {
        mvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_returns201WithToken() throws Exception {
        when(authService.registerPatient(any())).thenReturn(
                new TokenResponse("new.patient.token", Instant.parse("2026-01-01T10:00:00Z")));

        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName": "Rita Costa", "email": "rita@example.test", "password": "a-long-password"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("new.patient.token"));
    }

    @Test
    void register_withInvalidFields_returns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName": "Rita", "email": "not-an-email", "password": "short"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").value("must be between 10 and 72 characters"))
                .andExpect(jsonPath("$.errors.fullName").doesNotExist());
    }

    @Test
    void register_withTakenEmail_returns409() throws Exception {
        when(authService.registerPatient(any())).thenThrow(new EmailAlreadyUsedException());

        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName": "Rita Costa", "email": "ana@clinic.test", "password": "a-long-password"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("An account with this email already exists"));
    }
}
