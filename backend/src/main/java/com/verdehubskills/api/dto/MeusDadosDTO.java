package com.verdehubskills.api.dto;

import java.util.List;
import java.util.Map;

/**
 * Portabilidade e transparência (LGPD, arts. 18, II e V): tudo o que a plataforma
 * guarda sobre o titular, num só lugar, mais o estado dos consentimentos.
 */
public record MeusDadosDTO(
        String email,
        String papel,
        String nome,
        String municipio,
        String codigoAnonimo,
        Integer xp,
        List<String> competencias,
        List<Integer> trilhasConcluidas,
        CurriculoDTO curriculo,
        List<Map<String, Object>> consentimentos,
        Map<String, Object> perfil
) {}
