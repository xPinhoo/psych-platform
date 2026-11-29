package com.psychplatform.psychologist;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public endpoints: new patients browse the clinic's psychologists before booking. */
@RestController
@RequestMapping("/api/v1/psychologists")
public class PsychologistController {

    private final PsychologistService service;

    public PsychologistController(PsychologistService service) {
        this.service = service;
    }

    @GetMapping
    public List<PsychologistResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PsychologistResponse get(@PathVariable Long id) {
        return service.findById(id);
    }
}
