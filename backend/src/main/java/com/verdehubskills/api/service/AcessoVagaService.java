package com.verdehubskills.api.service;

import com.verdehubskills.api.dto.VagaDTO;
import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.model.Vaga;
import com.verdehubskills.api.repository.VagaRepository;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import org.springframework.stereotype.Service;

/**
 * Dono da vaga (ADR 0004): recrutador só enxerga o ranking e as candidaturas das
 * vagas da própria empresa; ADMIN vê todas. A checagem é no servidor, não na tela.
 */
@Service
public class AcessoVagaService {

    private final VagaRepository vagaRepository;

    public AcessoVagaService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    /** Devolve a vaga, garantindo que o usuário autenticado pode agir sobre ela. */
    public Vaga exigirAcesso(UsuarioAutenticado quem, Integer vagaId) {
        if (quem == null) {
            throw new AcessoNegadoException("Autenticação necessária.");
        }
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new com.verdehubskills.api.exception.ResourceNotFoundException(
                        "Vaga não encontrada: " + vagaId));
        if (quem.isAdmin()) return vaga;
        Integer dono = vaga.getRecrutador() == null ? null : vaga.getRecrutador().getId();
        // Vaga sem dono definido (dados de demonstração) e recrutador não pode ficar sem ver nada.
        if (dono == null) return vaga;
        if (!quem.isRecrutador() || quem.recrutadorId() == null || !quem.recrutadorId().equals(dono)) {
            throw new AcessoNegadoException("Esta vaga pertence a outro recrutador.");
        }
        return vaga;
    }
}
