package com.verdehubskills.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Edição do próprio perfil (LGPD, art. 18, III — correção).
 * Só o dono do dado envia isto: o talento_id e o usuario_id vêm do token, nunca do corpo.
 */
public record MeuPerfilRequestDTO(
        @Size(max = 150) String nome,
        @Email @Size(max = 150) String email,
        @Size(max = 9) String cep,
        @Size(max = 120) String logradouro,
        @Size(max = 20) String numero,
        @Size(max = 120) String complemento,
        @Size(max = 80) String bairro,
        @Size(max = 100) String municipio,
        @Size(max = 2) String estado,
        @Size(max = 40) String telefone,
        @Size(max = 10) String dataNascimento,
        @Size(max = 20) String genero,
        @Size(max = 60) String disponibilidade,
        @Size(max = 80) String areaProfissional,
        @Size(max = 300) String fotoUrl,
        @Size(max = 150) String tituloProfissional,
        @Size(max = 2000) String resumo,
        @Size(max = 2000) String experiencias,
        @Size(max = 2000) String formacao
) {}
