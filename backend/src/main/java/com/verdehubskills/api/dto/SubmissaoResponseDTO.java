package com.verdehubskills.api.dto;

import java.time.OffsetDateTime;

public record SubmissaoResponseDTO(
        Integer submissaoId,
        Integer talentoId,
        Integer desafioId,
        String urlEntrega,
        String status,
        OffsetDateTime dataSubmissao,
        String mensagem
) {
}
