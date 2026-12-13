package com.verdehubskills.api.dto;

import java.util.List;

/**
 * Linha da triagem. Nome, foto, gênero e CEP nunca entram aqui (RN-07): a identidade
 * só é liberada quando a entrevista é marcada.
 *
 * @param aderencia  aderência do talento às competências da vaga (0-100)
 * @param competencias competências validadas, com a proficiência
 * @param trilhasConcluidas quantas trilhas relacionadas à vaga o talento concluiu
 * @param ia          leitura da IA: pontos fortes, pontos fracos e recomendação
 */
public record RankingItemDTO(
        Integer posicao,
        String codigo,
        String municipio,
        Integer xp,
        double match,
        Integer talentoId,
        boolean candidatou,
        double aderencia,
        List<CompetenciaDTO> competencias,
        int trilhasConcluidas,
        AvaliacaoIaDTO ia
) {
}
