package com.psychplatform.auth;

import java.time.Instant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request body for POST /api/v1/auth/login. */
record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {
}

/** Request body for POST /api/v1/auth/register (new patients). */
record RegisterRequest(
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank @Email @Size(max = 255) String email,
        // BCrypt only uses the first 72 bytes of a password, so longer ones would be silently cut.
        @NotBlank @Size(min = 10, max = 72, message = "must be between 10 and 72 characters") String password) {
}

/** Response for a successful login or registration. */
record TokenResponse(String accessToken, Instant expiresAt) {
}

/** Response for GET /api/v1/auth/me. */
record MeResponse(Long id, String email, String role) {
}
