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
 * Admin revisa todas as entregas; recrutador revisa somente entregas de talentos
 * candidatos a vagas da própria empresa.
 */
@RestController
@RequestMapping("/api/validacao")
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

    /** Fila pendente do admin ou do recrutador dono das vagas às quais houve candidatura. */
    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @GetMapping("/submissoes")
    public ResponseEntity<List<Map<String, Object>>> submissoesPendentes(
            @AuthenticationPrincipal UsuarioAutenticado quem) {
        return ResponseEntity.ok(plataformaService.submissoesPendentes(quem));
    }

    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @PostMapping("/submissoes/{id}/aprovar")
    public ResponseEntity<SubmissaoResponseDTO> aprovar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                        @PathVariable Integer id,
                                                        @RequestBody(required = false) Map<String, Object> body) {
        Integer proficiencia = null;
        if (body != null && body.get("proficiencia") instanceof Number n) {
            proficiencia = n.intValue();
        }
        return ResponseEntity.ok(plataformaService.creditarXpDaAprovacao(quem, id, proficiencia));
    }

    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @PostMapping("/submissoes/{id}/reprovar")
    public ResponseEntity<SubmissaoResponseDTO> reprovar(
            @AuthenticationPrincipal UsuarioAutenticado quem, @PathVariable Integer id) {
        return ResponseEntity.ok(plataformaService.reprovarEntrega(quem, id));
    }
}
