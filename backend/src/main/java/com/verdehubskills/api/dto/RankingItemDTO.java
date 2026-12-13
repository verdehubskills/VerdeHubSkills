package com.verdehubskills.api.dto;

public record RankingItemDTO(
        Integer posicao,
        String codigo,
        String municipio,
        Integer xp,
        double match,
        Integer talentoId,
        boolean candidatou
) {
}
