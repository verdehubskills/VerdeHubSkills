package com.verdehubskills.api.dto;

/** Linha da lista de usuários no painel do admin. Nunca inclui hash de senha. */
public record UsuarioAdminDTO(
        Integer id,
        String email,
        String papel,
        boolean ativo,
        boolean pendente,
        boolean trocarSenha,
        String nomeExibicao,
        Integer talentoId,
        Integer recrutadorId,
        String empresa,
        String responsavel,
        String emailContato,
        String telefone,
        boolean exclusaoSolicitada,
        String novidades // "ACEITO", "RECUSADO" ou null (não escolheu)
) {}
