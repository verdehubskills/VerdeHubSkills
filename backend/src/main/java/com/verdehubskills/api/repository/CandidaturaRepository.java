package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Integer> {
    List<Candidatura> findByTalentoId(Integer talentoId);
    List<Candidatura> findByVagaId(Integer vagaId);
    Optional<Candidatura> findByTalentoIdAndVagaId(Integer talentoId, Integer vagaId);
    boolean existsByTalentoIdAndVagaId(Integer talentoId, Integer vagaId);
    void deleteByTalentoId(Integer talentoId);
}
