package com.verdehubskills.api.dto;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Resultado da entrega. O XP só é creditado quando o status é APROVADO; até lá a
 * entrega fica PENDENTE e o XP creditado é 0.
 */
public record SubmissaoResponseDTO(
        Integer submissaoId,
        Integer talentoId,
        Integer desafioId,
        String urlEntrega,
        String status,
        OffsetDateTime dataSubmissao,
        String mensagem,
        int xpCreditado,
        Integer xpTotal,
        String competenciaGravada,
        Map<String, Object> analiseIA
) {
}
