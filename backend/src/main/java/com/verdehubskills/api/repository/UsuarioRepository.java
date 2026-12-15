package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @Query("select u from Usuario u where lower(u.email) = lower(:email)")
    Optional<Usuario> buscarPorEmail(@Param("email") String email);

    Optional<Usuario> findByCpf(String cpf);

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCpf(String cpf);

    List<Usuario> findByPapelOrderByEmailAsc(String papel);

    /** Contas de talento de verdade (não os talentos de demonstração do seed). */
    List<Usuario> findByPapelAndTalentoIdIsNotNull(String papel);
}
