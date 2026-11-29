package com.psychplatform.auth;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A login account. Maps to the "app_user" table (V3). "user" alone is a reserved word in Postgres. */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Only set for PSYCHOLOGIST accounts. Kept as a plain id to avoid loading the psychologist on every login. */
    @Column(name = "psychologist_id")
    private Long psychologistId;

    /** Only set for PATIENT accounts. */
    @Column(name = "patient_id")
    private Long patientId;

    /** Filled by the database default (now()), so Hibernate never writes it. */
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected AppUser() {
        // required by JPA
    }

    public AppUser(String email, String passwordHash, Role role, Long psychologistId) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.psychologistId = psychologistId;
    }

    /** Factory method: the name says what kind of account this is, and the role can't be wrong. */
    public static AppUser patient(String email, String passwordHash, Long patientId) {
        var user = new AppUser(email, passwordHash, Role.PATIENT, null);
        user.patientId = patientId;
        return user;
    }

    public static AppUser psychologist(String email, String passwordHash, Long psychologistId) {
        return new AppUser(email, passwordHash, Role.PSYCHOLOGIST, psychologistId);
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public Long getPsychologistId() {
        return psychologistId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
