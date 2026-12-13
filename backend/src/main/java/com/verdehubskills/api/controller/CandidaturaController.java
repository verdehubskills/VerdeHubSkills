package com.verdehubskills.api.controller;

import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.AcessoVagaService;
import com.verdehubskills.api.service.CandidaturaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Candidatura do talento: é o que liga o cadastro do site à triagem do recrutador.
 * O talento_id vem do token — ninguém se candidata em nome de outro.
 */
@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController {

    private final CandidaturaService candidaturaService;
    private final AcessoVagaService acessoVagaService;

    public CandidaturaController(CandidaturaService candidaturaService,
                                 AcessoVagaService acessoVagaService) {
        this.candidaturaService = candidaturaService;
        this.acessoVagaService = acessoVagaService;
    }

    @PreAuthorize("hasRole('TALENTO')")
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> minhas(@AuthenticationPrincipal UsuarioAutenticado quem) {
        return ResponseEntity.ok(candidaturaService.minhas(quem));
    }

    /** Triagem do recrutador: só as candidaturas da vaga dele, sem nome nem foto. */
    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @GetMapping("/vaga")
    public ResponseEntity<List<Map<String, Object>>> daVaga(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                            @RequestParam("vaga") Integer vagaId) {
        acessoVagaService.exigirAcesso(quem, vagaId);
        return ResponseEntity.ok(candidaturaService.daVaga(vagaId));
    }

    @PreAuthorize("hasRole('TALENTO')")
    @PostMapping
    public ResponseEntity<Map<String, Object>> candidatar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                          @RequestBody Map<String, Object> body) {
        Object vaga = body.get("vagaId");
        Integer vagaId = vaga instanceof Number n ? n.intValue() : Integer.valueOf(String.valueOf(vaga));
        return ResponseEntity.status(HttpStatus.CREATED).body(candidaturaService.candidatar(quem, vagaId));
    }
}
