package com.psychplatform.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    // Real encoder with the lowest cost factor (4) so the tests stay fast.
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final TokenService tokenService = mock(TokenService.class);

    private AuthService service;
    private AppUser ana;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, encoder, tokenService);
        ana = new AppUser("ana@clinic.test", encoder.encode("correct-password"), Role.PSYCHOLOGIST, 1L);
    }

    @Test
    void login_withCorrectPassword_returnsToken() {
        var token = new TokenResponse("jwt", Instant.parse("2026-01-01T00:00:00Z"));
        when(users.findByEmail("ana@clinic.test")).thenReturn(Optional.of(ana));
        when(tokenService.issue(ana)).thenReturn(token);

        assertThat(service.login(new LoginRequest("ana@clinic.test", "correct-password"))).isEqualTo(token);
    }

    @Test
    void login_normalisesEmailCaseAndSpaces() {
        when(users.findByEmail("ana@clinic.test")).thenReturn(Optional.of(ana));

        service.login(new LoginRequest("  Ana@Clinic.TEST ", "correct-password"));

        verify(tokenService).issue(ana);
    }

    @Test
    void login_withWrongPassword_throws() {
        when(users.findByEmail("ana@clinic.test")).thenReturn(Optional.of(ana));

        assertThatThrownBy(() -> service.login(new LoginRequest("ana@clinic.test", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(tokenService, never()).issue(any());
    }

    @Test
    void login_withUnknownEmail_throwsSameException() {
        when(users.findByEmail("nobody@clinic.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("nobody@clinic.test", "whatever")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");
    }
}
