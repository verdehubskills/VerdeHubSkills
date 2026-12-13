package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.Talento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TalentoRepository extends JpaRepository<Talento, Integer> {
    Optional<Talento> findByCodigoAnonimo(String codigoAnonimo);
}
