package com.verdehubskills.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SolicitarEntrevistaRequestDTO(
        @NotNull(message = "vagaId e obrigatorio") Integer vagaId,
        @NotBlank(message = "talentoCodigo e obrigatorio") String talentoCodigo,
        Integer recrutadorId,
        String recrutadorEmpresa
) {
}
