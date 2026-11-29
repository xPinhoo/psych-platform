package com.psychplatform.psychologist;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psychplatform.auth.AppUser;
import com.psychplatform.auth.AppUserRepository;
import com.psychplatform.common.NotFoundException;

@Service
@Transactional(readOnly = true)
public class PsychologistService {

    private final PsychologistRepository repository;
    private final AppUserRepository users;

    public PsychologistService(PsychologistRepository repository, AppUserRepository users) {
        this.repository = repository;
        this.users = users;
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

    /** Dashboard for the logged-in user. The user id comes from the token, never from the request. */
    public DashboardResponse dashboardFor(Long userId) {
        Long psychologistId = users.findById(userId)
                .map(AppUser::getPsychologistId)
                .orElseThrow(() -> new NotFoundException("No psychologist profile linked to this account"));

        Psychologist p = repository.findById(psychologistId)
                .orElseThrow(() -> new NotFoundException("Psychologist " + psychologistId + " not found"));
        return new DashboardResponse(p.getId(), p.getFullName(), p.getSpecialty());
    }
}
