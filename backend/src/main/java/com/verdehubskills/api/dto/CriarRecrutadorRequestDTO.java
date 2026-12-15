package com.verdehubskills.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.verdehubskills.api.util.CnpjUtils;

/**
 * Dados que o ADMIN informa ao criar o acesso de uma empresa recrutadora.
 * O contato (e-mail da empresa, telefone, CNPJ, site) é dado do recrutador:
 * fica guardado e é usado nas vagas e nas entrevistas, nunca no ranking do talento.
 */
public record CriarRecrutadorRequestDTO(
        @NotBlank @Size(max = 150) String nomeEmpresa,
        @NotBlank @Size(max = 100) String responsavel,
        @NotBlank @Email @Size(max = 150) String email,
        @Email @Size(max = 150) String emailContato,
        @Size(max = 40) String telefone,
        @NotBlank @Size(max = 20) String cnpj,
        @Size(max = 150) String site
) {
    @AssertTrue(message = "Informe um CNPJ válido com 14 dígitos e verificadores corretos.")
    public boolean isCnpjValido() {
        return CnpjUtils.valido(cnpj);
    }
}
