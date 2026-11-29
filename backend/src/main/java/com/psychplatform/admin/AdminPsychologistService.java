package com.psychplatform.admin;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psychplatform.auth.AccountService;
import com.psychplatform.auth.AppUser;
import com.psychplatform.auth.AppUserRepository;
import com.psychplatform.auth.Role;
import com.psychplatform.psychologist.Psychologist;
import com.psychplatform.psychologist.PsychologistRepository;

@Service
@Transactional(readOnly = true)
public class AdminPsychologistService {

    private final PsychologistRepository psychologists;
    private final AppUserRepository users;
    private final AccountService accounts;

    public AdminPsychologistService(PsychologistRepository psychologists, AppUserRepository users,
                                    AccountService accounts) {
        this.psychologists = psychologists;
        this.users = users;
        this.accounts = accounts;
    }

    /**
     * Every psychologist with their login email. Exactly TWO queries no matter how many
     * psychologists there are: load all psychologists, load all psychologist logins, join them
     * in memory. Looking up each psychologist's login one by one would be the "N+1 queries" problem.
     */
    public List<AdminPsychologistResponse> list() {
        Map<Long, String> emailByPsychologistId = users.findAllByRole(Role.PSYCHOLOGIST).stream()
                .filter(u -> u.getPsychologistId() != null)
                .collect(Collectors.toMap(AppUser::getPsychologistId, AppUser::getEmail));

        return psychologists.findAllByOrderByFullNameAsc().stream()
                .map(p -> new AdminPsychologistResponse(
                        p.getId(), p.getFullName(), p.getSpecialty(), emailByPsychologistId.get(p.getId())))
                .toList();
    }

    /** Profile + PSYCHOLOGIST login in one transaction: both are saved, or neither is. */
    @Transactional
    public AdminPsychologistResponse create(CreatePsychologistRequest request) {
        String email = accounts.checkEmailAvailable(request.email());

        Psychologist p = psychologists.save(new Psychologist(
                request.fullName().trim(), request.specialty().trim(), blankToNull(request.bio())));
        accounts.createPsychologistLogin(email, request.password(), p.getId());

        return new AdminPsychologistResponse(p.getId(), p.getFullName(), p.getSpecialty(), email);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
