package com.psychplatform.auth;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * The one place that creates login accounts. Patient self-registration (AuthService) and
 * admin-created psychologists (AdminPsychologistService) both go through here, so email
 * normalisation, password hashing and the duplicate-email rules can't drift apart.
 *
 * Callers run inside their own @Transactional method, so the account and the profile it
 * belongs to are saved (or rolled back) together.
 */
@Service
public class AccountService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** "  Ana@Clinic.TEST " → "ana@clinic.test", so logins don't depend on how the email was typed. */
    public static String normaliseEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Fast, friendly check before creating anything. Returns the normalised email.
     * Not a guarantee on its own: see {@link #saveNew}.
     */
    public String checkEmailAvailable(String email) {
        String normalised = normaliseEmail(email);
        if (users.existsByEmail(normalised)) {
            throw new EmailAlreadyUsedException();
        }
        return normalised;
    }

    public AppUser createPatientLogin(String email, String rawPassword, Long patientId) {
        return saveNew(AppUser.patient(normaliseEmail(email), passwordEncoder.encode(rawPassword), patientId));
    }

    public AppUser createPsychologistLogin(String email, String rawPassword, Long psychologistId) {
        return saveNew(AppUser.psychologist(normaliseEmail(email), passwordEncoder.encode(rawPassword), psychologistId));
    }

    /**
     * Two requests with the same email can both pass checkEmailAvailable at the same moment.
     * The UNIQUE constraint in the database is the real guarantee; flushing now makes its
     * violation surface here, where we turn it into a 409.
     */
    private AppUser saveNew(AppUser user) {
        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException();
        }
    }
}
