package com.verdehubskills.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo de POST /api/admin/recrutadores. Só ADMIN chama. O recrutador recebe uma
 * senha temporária e é obrigado a trocá-la no primeiro acesso (ADR 0004).
 */
public record CriarRecrutadorRequestDTO(
        @NotBlank @Size(max = 150) String nomeEmpresa,
        @NotBlank @Size(max = 100) String responsavel,
        @NotBlank @Email @Size(max = 150) String email
) {}
