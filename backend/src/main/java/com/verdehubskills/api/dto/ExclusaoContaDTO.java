package com.verdehubskills.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Pedido de exclusão dos dados (LGPD, art. 18, VI). A senha é exigida porque a ação
 * é irreversível; o dado é anonimizado e o vínculo de login é apagado.
 */
public record ExclusaoContaDTO(
        @NotBlank String senha,
        @NotBlank @Pattern(regexp = "\\d{6}", message = "Informe o código de 6 dígitos enviado por e-mail.")
        String codigo
) {}
