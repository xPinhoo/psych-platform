package com.psychplatform.auth;

import java.time.Instant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Request body for POST /api/v1/auth/login. */
record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {
}

/** Response for a successful login. */
record TokenResponse(String accessToken, Instant expiresAt) {
}

/** Response for GET /api/v1/auth/me. */
record MeResponse(Long id, String email, String role) {
}
