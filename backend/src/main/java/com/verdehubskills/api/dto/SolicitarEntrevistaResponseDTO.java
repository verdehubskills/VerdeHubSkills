package com.verdehubskills.api.dto;

public record SolicitarEntrevistaResponseDTO(
        boolean sucesso,
        Integer solicitacaoId,
        Integer vagaId,
        String talentoCodigo,
        String nomeCompleto,
        String email,
        String municipio,
        String mensagem
) {
}
