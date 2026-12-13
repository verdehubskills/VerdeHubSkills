package com.verdehubskills.api.dto;

import java.util.List;

public record VagaCandidatosResponseDTO(
        Integer vagaId,
        String tituloCargo,
        String municipio,
        String modalidade,
        int totalCandidatos,
        String equidadeTerritorial,
        List<CandidatoRankingDTO> ranking
) {
}
