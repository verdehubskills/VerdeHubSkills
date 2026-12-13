package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.TalentoTrilha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TalentoTrilhaRepository extends JpaRepository<TalentoTrilha, Integer> {
    List<TalentoTrilha> findByTalentoId(Integer talentoId);
    boolean existsByTalentoIdAndTrilhaId(Integer talentoId, Integer trilhaId);
    void deleteByTalentoId(Integer talentoId);
}
