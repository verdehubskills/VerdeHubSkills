package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.SubmissaoResponseDTO;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.PlataformaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Validação da entrega. Só o ADMIN (mentor da plataforma) aprova: é a aprovação que
 * credita XP e grava a competência comprovada no perfil do talento.
 */
@RestController
@RequestMapping("/api/validacao")
@PreAuthorize("hasRole('ADMIN')")
public class ValidacaoController {

    private final PlataformaService plataformaService;

    public ValidacaoController(PlataformaService plataformaService) {
        this.plataformaService = plataformaService;
    }

    /** Entregas do próprio talento: alimenta as notificações (aprovada / em análise). */
    @PreAuthorize("hasAnyRole('TALENTO','ADMIN')")
    @GetMapping("/minhas-entregas")
    public ResponseEntity<List<Map<String, Object>>> minhasEntregas(
            @AuthenticationPrincipal UsuarioAutenticado quem) {
        return ResponseEntity.ok(plataformaService.minhasEntregas(quem));
    }

    /** Fila de entregas esperando aprovação: é o que o admin vê para aprovar e liberar XP. */
    @GetMapping("/submissoes")
    public ResponseEntity<List<Map<String, Object>>> submissoesPendentes(
            @AuthenticationPrincipal UsuarioAutenticado quem) {
        return ResponseEntity.ok(plataformaService.submissoesPendentes());
    }

    @PostMapping("/submissoes/{id}/aprovar")
    public ResponseEntity<SubmissaoResponseDTO> aprovar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                        @PathVariable Integer id,
                                                        @RequestBody(required = false) Map<String, Object> body) {
        Integer proficiencia = null;
        if (body != null && body.get("proficiencia") instanceof Number n) {
            proficiencia = n.intValue();
        }
        return ResponseEntity.ok(plataformaService.creditarXpDaAprovacao(id, proficiencia));
    }
}
