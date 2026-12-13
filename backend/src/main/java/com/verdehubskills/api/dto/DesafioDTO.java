package com.verdehubskills.api.dto;

public record DesafioDTO(
        Integer id,
        Integer trilhaId,
        String titulo,
        String categoria,
        Integer nivelDificuldade,
        Integer xpRecompensa,
        String descricao,
        String statusSubmissao
) {
}
