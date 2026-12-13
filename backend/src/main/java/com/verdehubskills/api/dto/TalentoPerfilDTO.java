package com.verdehubskills.api.dto;

import java.util.List;

public record TalentoPerfilDTO(
        Integer id,
        String codigoAnonimo,
        String municipio,
        Integer nivelXp,
        List<CompetenciaDTO> competencias
) {
}
