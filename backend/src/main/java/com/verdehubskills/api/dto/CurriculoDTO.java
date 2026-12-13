package com.verdehubskills.api.dto;

/** Currículo do próprio talento. Dado pessoal: só o dono e o admin acessam. */
public record CurriculoDTO(
        String tituloProfissional,
        String resumo,
        String experiencias,
        String formacao
) {}
