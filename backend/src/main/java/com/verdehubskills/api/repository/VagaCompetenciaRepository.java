package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.VagaCompetencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VagaCompetenciaRepository extends JpaRepository<VagaCompetencia, Integer> {
    List<VagaCompetencia> findByVagaId(Integer vagaId);
}
