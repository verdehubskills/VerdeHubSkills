package com.verdehubskills.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarVagaRequestDTO(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Size(max = 100) String municipio,
        @NotBlank String modalidade
) {
}
