package com.psychplatform.admin;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/** Clinic administration: managing the clinic's psychologists. ADMIN only. */
@RestController
@RequestMapping("/api/v1/admin/psychologists")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPsychologistController {

    private final AdminPsychologistService service;

    public AdminPsychologistController(AdminPsychologistService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminPsychologistResponse> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminPsychologistResponse create(@Valid @RequestBody CreatePsychologistRequest request) {
        return service.create(request);
    }
}
