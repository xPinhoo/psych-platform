package com.psychplatform.psychologist;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psychplatform.common.NotFoundException;

@Service
@Transactional(readOnly = true)
public class PsychologistService {

    private final PsychologistRepository repository;

    public PsychologistService(PsychologistRepository repository) {
        this.repository = repository;
    }

    public List<PsychologistResponse> findAll() {
        return repository.findAllByOrderByFullNameAsc().stream()
                .map(PsychologistResponse::from)
                .toList();
    }

    public PsychologistResponse findById(Long id) {
        return repository.findById(id)
                .map(PsychologistResponse::from)
                .orElseThrow(() -> new NotFoundException("Psychologist " + id + " not found"));
    }
}
