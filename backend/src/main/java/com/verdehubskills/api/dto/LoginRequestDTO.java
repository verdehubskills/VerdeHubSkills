package com.verdehubskills.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(
        @JsonAlias({"email", "cpf"}) @NotBlank @Size(max = 150) String identificador,
        @NotBlank String senha
) {}
