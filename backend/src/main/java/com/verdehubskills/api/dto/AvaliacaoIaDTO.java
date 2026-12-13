package com.verdehubskills.api.dto;

import java.util.List;

/**
 * Leitura da IA para a triagem às cegas. A IA NÃO decide: ela mostra pontos fortes,
 * pontos fracos e uma recomendação; quem chama para a entrevista é o recrutador.
 * Sem competência validada a IA não inventa critério (fortes vazio, fonte "sem-evidencia").
 */
public record AvaliacaoIaDTO(
        String fonte,
        String resumo,
        List<String> fortes,
        List<String> fracos,
        String recomendacao,
        double score
) {
}
