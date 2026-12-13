package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.TalentoCompetencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TalentoCompetenciaRepository extends JpaRepository<TalentoCompetencia, Integer> {
    List<TalentoCompetencia> findByTalentoId(Integer talentoId);
    void deleteByTalentoId(Integer talentoId);
}
