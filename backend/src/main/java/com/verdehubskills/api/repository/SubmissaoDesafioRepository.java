package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.SubmissaoDesafio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissaoDesafioRepository extends JpaRepository<SubmissaoDesafio, Integer> {
    List<SubmissaoDesafio> findByTalentoId(Integer talentoId);
}
