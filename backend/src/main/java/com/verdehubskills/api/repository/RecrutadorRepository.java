package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.Recrutador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecrutadorRepository extends JpaRepository<Recrutador, Integer> {
    Optional<Recrutador> findByNomeEmpresaIgnoreCase(String nomeEmpresa);
}
