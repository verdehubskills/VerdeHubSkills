package com.verdehubskills.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Troca de senha do próprio usuário (obrigatória no primeiro acesso do recrutador convidado). */
public record TrocarSenhaRequestDTO(
        @NotBlank String senhaAtual,
        @NotBlank @Size(min = 8, max = 72) String novaSenha
) {}
