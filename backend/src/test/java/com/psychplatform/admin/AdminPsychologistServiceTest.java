package com.psychplatform.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.psychplatform.auth.AccountService;
import com.psychplatform.auth.AppUser;
import com.psychplatform.auth.AppUserRepository;
import com.psychplatform.auth.EmailAlreadyUsedException;
import com.psychplatform.auth.Role;
import com.psychplatform.psychologist.Psychologist;
import com.psychplatform.psychologist.PsychologistRepository;

class AdminPsychologistServiceTest {

    private final PsychologistRepository psychologists = mock(PsychologistRepository.class);
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private AdminPsychologistService service;

    private final CreatePsychologistRequest request = new CreatePsychologistRequest(
            " Tiago Moreira ", "Trauma and PTSD", "  ", " Tiago@Clinic.TEST ", "tiago-dev-password");

    @BeforeEach
    void setUp() {
        service = new AdminPsychologistService(psychologists, users, new AccountService(users, encoder));
    }

    @Test
    void create_savesProfileAndLinkedPsychologistLogin() {
        when(psychologists.save(any())).thenAnswer(i -> i.getArgument(0));
        when(users.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));

        AdminPsychologistResponse result = service.create(request);

        ArgumentCaptor<Psychologist> profile = ArgumentCaptor.forClass(Psychologist.class);
        verify(psychologists).save(profile.capture());
        assertThat(profile.getValue().getFullName()).isEqualTo("Tiago Moreira");
        assertThat(profile.getValue().getBio()).isNull(); // blank bio stored as null

        ArgumentCaptor<AppUser> login = ArgumentCaptor.forClass(AppUser.class);
        verify(users).saveAndFlush(login.capture());
        assertThat(login.getValue().getRole()).isEqualTo(Role.PSYCHOLOGIST);
        assertThat(login.getValue().getEmail()).isEqualTo("tiago@clinic.test");
        assertThat(encoder.matches("tiago-dev-password", login.getValue().getPasswordHash())).isTrue();

        assertThat(result.email()).isEqualTo("tiago@clinic.test");
    }

    @Test
    void create_withTakenEmail_savesNothing() {
        when(users.existsByEmail("tiago@clinic.test")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(EmailAlreadyUsedException.class);
        verify(psychologists, never()).save(any());
    }

    @Test
    void list_joinsLoginsInMemory_andLeavesEmailNullWithoutLogin() {
        when(psychologists.findAllByOrderByFullNameAsc()).thenReturn(List.of(
                new Psychologist("Ana Ribeiro", "CBT", null),
                new Psychologist("Miguel Santos", "Couples", null)));
        // Like the seeded demo data: psychologists that have no login yet.
        when(users.findAllByRole(Role.PSYCHOLOGIST)).thenReturn(List.of());

        List<AdminPsychologistResponse> rows = service.list();

        assertThat(rows).extracting(AdminPsychologistResponse::fullName)
                .containsExactly("Ana Ribeiro", "Miguel Santos");
        assertThat(rows).allSatisfy(r -> assertThat(r.email()).isNull());
    }
}
