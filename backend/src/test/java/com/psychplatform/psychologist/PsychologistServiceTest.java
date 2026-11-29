package com.psychplatform.psychologist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.psychplatform.common.NotFoundException;

/** Pure unit test: no Spring, the repository is mocked. Fast and isolated. */
@ExtendWith(MockitoExtension.class)
class PsychologistServiceTest {

    @Mock
    PsychologistRepository repository;

    @InjectMocks
    PsychologistService service;

    @Test
    void findAll_mapsEntitiesToResponses() {
        when(repository.findAllByOrderByFullNameAsc())
                .thenReturn(List.of(new Psychologist("Ana Ribeiro", "CBT", "bio")));

        List<PsychologistResponse> result = service.findAll();

        assertThat(result).singleElement()
                .extracting(PsychologistResponse::fullName)
                .isEqualTo("Ana Ribeiro");
    }

    @Test
    void findById_throwsWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(42L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("42");
    }
}
