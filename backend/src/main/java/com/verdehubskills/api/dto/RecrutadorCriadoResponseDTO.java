package com.verdehubskills.api.dto;

/**
 * Resposta da criação de recrutador pelo admin. A senha temporária aparece UMA vez,
 * para o admin repassar; o recrutador é obrigado a trocá-la no primeiro acesso.
 */
public record RecrutadorCriadoResponseDTO(
        Integer usuarioId,
        Integer recrutadorId,
        String email,
        String senhaTemporaria,
        boolean trocarSenha,
        String mensagem,
        String empresa,
        String responsavel,
        String emailContato,
        String telefone,
        String cnpj,
        String site
) {}
