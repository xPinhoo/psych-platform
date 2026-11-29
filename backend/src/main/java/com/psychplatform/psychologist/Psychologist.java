package com.psychplatform.psychologist;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity: maps to the "psychologist" table created by Flyway (V1__init.sql).
 * Entities stay inside the backend; the API exposes {@link PsychologistResponse} instead.
 */
@Entity
@Table(name = "psychologist")
public class Psychologist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String specialty;

    private String bio;

    protected Psychologist() {
        // required by JPA
    }

    public Psychologist(String fullName, String specialty, String bio) {
        this.fullName = fullName;
        this.specialty = specialty;
        this.bio = bio;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public String getBio() {
        return bio;
    }
}
