package com.psychplatform.auth;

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
    private final AccountService accounts;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    /**
     * BCrypt hash of a random value, used when the email doesn't exist. Checking the password
     * against it takes as long as a real check, so response time doesn't reveal whether an
     * email is registered (a "timing attack").
     */
    private final String dummyHash;

    public AuthService(AppUserRepository users, PatientRepository patients, AccountService accounts,
                       PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.patients = patients;
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    public TokenResponse login(LoginRequest request) {
        String email = AccountService.normaliseEmail(request.email());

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
     * Creates a patient record + a PATIENT login in ONE transaction: if saving the login fails,
     * the patient row is rolled back too, so we never leave a patient without an account.
     * The role is fixed here; the request has no role field, so this can never create staff.
     * Returns a token so the new patient is logged in straight away.
     */
    @Transactional
    public TokenResponse registerPatient(RegisterRequest request) {
        String email = accounts.checkEmailAvailable(request.email());
        Patient patient = patients.save(new Patient(request.fullName().trim()));
        AppUser user = accounts.createPatientLogin(email, request.password(), patient.getId());
        return tokenService.issue(user);
    }
}
