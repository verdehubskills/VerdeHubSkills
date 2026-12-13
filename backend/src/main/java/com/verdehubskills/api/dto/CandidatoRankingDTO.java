package com.verdehubskills.api.dto;

public record CandidatoRankingDTO(
        Integer posicao,
        String codigoAnonimo,
        String municipio,
        double percentualMatch,
        String statusBadge,
        boolean dadosPessoaisLiberados
) {
}
