package com.psychplatform.psychologist;

/** DTO returned by the REST API. Keeps the API contract separate from the database model. */
public record PsychologistResponse(Long id, String fullName, String specialty, String bio) {

    static PsychologistResponse from(Psychologist p) {
        return new PsychologistResponse(p.getId(), p.getFullName(), p.getSpecialty(), p.getBio());
    }
}
