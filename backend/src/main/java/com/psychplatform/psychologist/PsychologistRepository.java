package com.psychplatform.psychologist;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PsychologistRepository extends JpaRepository<Psychologist, Long> {

    List<Psychologist> findAllByOrderByFullNameAsc();
}
