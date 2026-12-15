package com.verdehubskills.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CriarVagaRequestDTO(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Size(max = 100) String municipio,
        @NotBlank String modalidade,
        @NotBlank @Size(max = 3000) String descricao,
        @Size(max = 100) String faixaSalarial,
        @Size(max = 100) String tipoContrato,
        @Size(max = 100) String jornada,
        @Size(max = 2000) String beneficios,
        LocalDate prazoCandidatura,
        @NotEmpty List<@Valid CompetenciaVagaRequestDTO> competenciasExigidas
) {
}
