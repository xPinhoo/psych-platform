package com.psychplatform.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/v1/admin/psychologists: the public profile + the login, created together. */
record CreatePsychologistRequest(
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank @Size(max = 200) String specialty,
        @Size(max = 2000) String bio,
        @NotBlank @Email @Size(max = 255) String email,
        // Same rule as patient sign-up: BCrypt ignores everything past 72 bytes.
        @NotBlank @Size(min = 10, max = 72, message = "must be between 10 and 72 characters") String password) {
}

/**
 * One row of the admin's psychologist list. Unlike the public list it includes the login email,
 * which is null for psychologists that don't have an account yet (e.g. the seeded demo data).
 */
record AdminPsychologistResponse(Long id, String fullName, String specialty, String email) {
}
