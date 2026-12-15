package com.verdehubskills.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Pedido de exclusão dos dados (LGPD, art. 18, VI). A senha é exigida porque a ação
 * é irreversível; o dado é anonimizado e o vínculo de login é apagado.
 */
public record ExclusaoContaDTO(
        @NotBlank String senha
) {}
