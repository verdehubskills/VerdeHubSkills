package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.MeuPerfilRequestDTO;
import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.dto.PerfilCompletoDTO;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.PlataformaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Perfil completo do próprio talento: nome, e-mail, CEP, endereço, telefone, data de
 * nascimento, foto e currículo. O talento_id vem do token — ninguém edita o perfil de
 * outra pessoa (LGPD, art. 18, III).
 */
@RestController
@RequestMapping("/api/lgpd/perfil")
public class PerfilController {

    private final PlataformaService plataformaService;

    public PerfilController(PlataformaService plataformaService) {
        this.plataformaService = plataformaService;
    }

    /** O ADMIN só consulta: não altera dados de candidato. */
    private static void exigirTalento(UsuarioAutenticado quem) {
        if (quem == null || !"TALENTO".equals(quem.papel())) {
            throw new AcessoNegadoException("Só o próprio talento edita o perfil de candidato.");
        }
    }

    @GetMapping
    public ResponseEntity<PerfilCompletoDTO> ver(@AuthenticationPrincipal UsuarioAutenticado quem) {
        exigirTalento(quem);
        return ResponseEntity.ok(plataformaService.perfilCompleto(quem.talentoId()));
    }

    @PatchMapping
    public ResponseEntity<PerfilCompletoDTO> salvar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                    @RequestBody MeuPerfilRequestDTO body) {
        exigirTalento(quem);
        return ResponseEntity.ok(plataformaService.salvarPerfilCompleto(quem.talentoId(), body));
    }
}
