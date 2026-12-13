package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.Trilha;
import org.springframework.data.jpa.repository.JpaRepository;

/** Trilhas de aprendizagem: usadas nas estatísticas e no catálogo do talento. */
public interface TrilhaRepository extends JpaRepository<Trilha, Integer> {
}
