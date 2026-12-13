package com.verdehubskills.api.dto;

import java.util.List;

/**
 * Perfil do talento, só com o que é dele. O ranking continua às cegas: fora daqui,
 * nome e e-mail não aparecem; o nome só é revelado quando o talento autoriza entrevista.
 */
public record TalentoPerfilDTO(
        Integer id,
        String codigoAnonimo,
        String municipio,
        Integer nivelXp,
        String nome,
        List<CompetenciaDTO> competencias,
        List<Integer> trilhasConcluidas,
        int desafiosEntregues,
        int desafiosAprovados,
        CurriculoDTO curriculo
) {
}
