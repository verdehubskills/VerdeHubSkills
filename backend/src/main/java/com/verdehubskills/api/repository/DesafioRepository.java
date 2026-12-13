package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.Desafio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DesafioRepository extends JpaRepository<Desafio, Integer> {
    List<Desafio> findAllByOrderByIdAsc();
}
