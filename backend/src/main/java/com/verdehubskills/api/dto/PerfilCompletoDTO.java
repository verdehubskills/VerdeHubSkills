package com.verdehubskills.api.dto;

import java.util.List;

/**
 * Perfil completo do talento para a tela "Meu perfil". Dado pessoal: só o titular
 * (e o admin, para moderação) recebe isto. O recrutador continua vendo o ranking às cegas.
 */
public record PerfilCompletoDTO(
        Integer id,
        String codigoAnonimo,
        String nome,
        String email,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String municipio,
        String estado,
        String telefone,
        String dataNascimento,
        String genero,
        String disponibilidade,
        String areaProfissional,
        String fotoUrl,
        Integer xp,
        int percentualCurriculo,
        CurriculoDTO curriculo,
        List<CompetenciaDTO> competencias,
        List<Integer> trilhasConcluidas,
        int desafiosEntregues,
        int desafiosAprovados,
        String statusModeracao,
        String motivoModeracao
) {}
