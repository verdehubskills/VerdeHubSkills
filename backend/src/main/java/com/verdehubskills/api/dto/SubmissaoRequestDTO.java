package com.verdehubskills.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubmissaoRequestDTO(
        @NotNull(message = "talentoId e obrigatorio") Integer talentoId,
        @NotNull(message = "desafioId e obrigatorio") Integer desafioId,
        @NotBlank(message = "urlEntrega e obrigatoria") String urlEntrega
) {
}
