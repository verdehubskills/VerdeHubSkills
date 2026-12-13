package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.CurriculoDTO;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.PlataformaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Currículo do próprio talento (LGPD, art. 18, III — correção de dados).
 * O talento_id vem do token: ninguém edita o currículo de outra pessoa.
 */
@RestController
@RequestMapping("/api/lgpd/curriculo")
public class CurriculoController {

    private final PlataformaService plataformaService;

    public CurriculoController(PlataformaService plataformaService) {
        this.plataformaService = plataformaService;
    }

    @PatchMapping
    public ResponseEntity<Map<String, Object>> salvar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                      @RequestBody CurriculoDTO body) {
        CurriculoDTO salvo = plataformaService.salvarCurriculo(quem.talentoId(), body);
        return ResponseEntity.ok(Map.of("sucesso", true, "curriculo", salvo));
    }
}
