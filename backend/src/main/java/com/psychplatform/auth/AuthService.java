package com.psychplatform.auth;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psychplatform.patient.Patient;
import com.psychplatform.patient.PatientRepository;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final AppUserRepository users;
    private final PatientRepository patients;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    /**
     * BCrypt hash of a random value, used when the email doesn't exist. Checking the password
     * against it takes as long as a real check, so response time doesn't reveal whether an
     * email is registered (a "timing attack").
     */
    private final String dummyHash;

    public AuthService(AppUserRepository users, PatientRepository patients,
                       PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.patients = patients;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    public TokenResponse login(LoginRequest request) {
        String email = normalise(request.email());

        AppUser user = users.findByEmail(email).orElse(null);
        if (user == null) {
            passwordEncoder.matches(request.password(), dummyHash);
            throw new InvalidCredentialsException();
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return tokenService.issue(user);
    }

    /**
     * Creates a patient record + a PATIENT login in ONE transaction: if saving the user fails,
     * the patient row is rolled back too, so we never leave a patient without an account.
     * Returns a token so the new patient is logged in straight away.
     */
    @Transactional
    public TokenResponse registerPatient(RegisterRequest request) {
        String email = normalise(request.email());

        // Fast, friendly check for the common case...
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        Patient patient = patients.save(new Patient(request.fullName().trim()));
        AppUser user = AppUser.patient(email, passwordEncoder.encode(request.password()), patient.getId());
        try {
            // ...but two sign-ups with the same email at the same moment can both pass the check
            // above. The UNIQUE constraint in the database is the real guarantee; flush now so
            // its violation surfaces here and we can turn it into a 409.
            user = users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException();
        }
        return tokenService.issue(user);
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
