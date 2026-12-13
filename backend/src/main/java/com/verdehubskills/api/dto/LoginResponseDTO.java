package com.verdehubskills.api.dto;

/** Resposta de login e de cadastro. O front guarda o token e manda em Authorization: Bearer. */
public record LoginResponseDTO(
        String accessToken,
        String tokenType,
        long expiraEmMinutos,
        Integer usuarioId,
        String email,
        String papel,
        Integer talentoId,
        Integer recrutadorId,
        String nomeExibicao,
        boolean trocarSenha
) {
    public static LoginResponseDTO of(String token, long minutos, Integer usuarioId, String email, String papel,
                                      Integer talentoId, Integer recrutadorId, String nomeExibicao, boolean trocarSenha) {
        return new LoginResponseDTO(token, "Bearer", minutos, usuarioId, email, papel, talentoId, recrutadorId,
                nomeExibicao, trocarSenha);
    }
}
