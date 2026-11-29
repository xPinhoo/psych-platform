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
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.psychplatform.patient.Patient;
import com.psychplatform.patient.PatientRepository;

class AuthServiceTest {

    // Real encoder with the lowest cost factor (4) so the tests stay fast.
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final PatientRepository patients = mock(PatientRepository.class);
    private final TokenService tokenService = mock(TokenService.class);

    private AuthService service;
    private AppUser ana;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, patients, new AccountService(users, encoder), encoder, tokenService);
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

    // ---- registration ----

    private final RegisterRequest newPatient =
            new RegisterRequest("  Rita Costa ", " Rita@Example.TEST", "a-long-password");

    @Test
    void registerPatient_savesPatientAndHashedPatientLogin() {
        when(patients.save(any())).thenAnswer(i -> i.getArgument(0));
        when(users.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));

        service.registerPatient(newPatient);

        ArgumentCaptor<Patient> patient = ArgumentCaptor.forClass(Patient.class);
        verify(patients).save(patient.capture());
        assertThat(patient.getValue().getFullName()).isEqualTo("Rita Costa");

        ArgumentCaptor<AppUser> user = ArgumentCaptor.forClass(AppUser.class);
        verify(users).saveAndFlush(user.capture());
        assertThat(user.getValue().getEmail()).isEqualTo("rita@example.test");
        assertThat(user.getValue().getRole()).isEqualTo(Role.PATIENT);
        assertThat(user.getValue().getPasswordHash()).isNotEqualTo("a-long-password");
        assertThat(encoder.matches("a-long-password", user.getValue().getPasswordHash())).isTrue();
        verify(tokenService).issue(user.getValue());
    }

    @Test
    void registerPatient_withExistingEmail_throwsWithoutSaving() {
        when(users.existsByEmail("rita@example.test")).thenReturn(true);

        assertThatThrownBy(() -> service.registerPatient(newPatient))
                .isInstanceOf(EmailAlreadyUsedException.class);
        verify(patients, never()).save(any());
    }

    @Test
    void registerPatient_whenDatabaseRejectsDuplicate_throwsConflict() {
        // Simulates the race: the existsByEmail check passed, but another request saved first.
        when(patients.save(any())).thenAnswer(i -> i.getArgument(0));
        when(users.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uq email"));

        assertThatThrownBy(() -> service.registerPatient(newPatient))
                .isInstanceOf(EmailAlreadyUsedException.class);
    }
}
