package com.verdehubskills.api.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.verdehubskills.api.util.CpfUtils;

/**
 * Corpo de POST /api/auth/cadastro. Não tem campo de papel, de propósito: o servidor
 * grava TALENTO. Exige o aceite explícito dos Termos e da Política de Privacidade
 * (LGPD, art. 8º): sem consentimento registrado, não há cadastro.
 */
public record CadastroTalentoRequestDTO(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Pattern(regexp = "\\d{6}", message = "Informe o código de 6 dígitos enviado por e-mail.")
        String codigoEmail,
        @NotBlank @Size(max = 14) String cpf,
        @NotBlank @Size(min = 8, max = 72) String senha,
        @NotBlank @Size(max = 100) String municipio,
        @AssertTrue(message = "É necessário aceitar os Termos de Uso e a Política de Privacidade.") Boolean aceiteTermos,
        Boolean aceiteMarketing
) {
    @AssertTrue(message = "Informe um CPF válido com 11 dígitos verificadores corretos.")
    public boolean isCpfValido() {
        return CpfUtils.valido(cpf);
    }
}
