package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.Consentimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsentimentoRepository extends JpaRepository<Consentimento, Integer> {
    List<Consentimento> findByUsuarioIdOrderByDataAceiteDesc(Integer usuarioId);
    Optional<Consentimento> findFirstByUsuarioIdAndFinalidadeAndAceitoTrueOrderByDataAceiteDesc(
            Integer usuarioId, String finalidade);
    List<Consentimento> findByUsuarioIdAndFinalidade(Integer usuarioId, String finalidade);
}
