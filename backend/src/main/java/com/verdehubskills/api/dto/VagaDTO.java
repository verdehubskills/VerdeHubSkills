package com.verdehubskills.api.dto;

public record VagaDTO(
        Integer id,
        String titulo,
        String empresa,
        String municipio,
        String modalidade,
        String status,
        Integer recrutadorId
) {
}
