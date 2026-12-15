package com.verdehubskills.api.dto;

import java.time.LocalDate;
import java.util.List;

public record VagaDTO(
        Integer id,
        String titulo,
        String empresa,
        String municipio,
        String modalidade,
        String status,
        Integer recrutadorId,
        String descricao,
        List<CompetenciaVagaDTO> competenciasExigidas,
        String faixaSalarial,
        String tipoContrato,
        String jornada,
        String beneficios,
        LocalDate prazoCandidatura
) {
}
