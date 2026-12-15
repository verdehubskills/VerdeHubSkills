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

    /** Detalhamento profissional da candidatura; identidade e contato continuam ocultos. */
    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @GetMapping("/detalhes")
    public ResponseEntity<Map<String, Object>> detalhes(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                        @RequestParam("vagaId") Integer vagaId,
                                                        @RequestParam("talentoId") Integer talentoId) {
        acessoVagaService.exigirAcesso(quem, vagaId);
        return ResponseEntity.ok(candidaturaService.detalhes(vagaId, talentoId));
    }

    /** O recrutador pede a entrevista: é isso que libera o nome na triagem. */
    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @PostMapping("/entrevista")
    public ResponseEntity<Map<String, Object>> solicitarEntrevista(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                                  @RequestBody Map<String, Object> body) {
        Integer vagaId = inteiro(body.get("vagaId"));
        Integer talentoId = inteiro(body.get("talentoId"));
        acessoVagaService.exigirAcesso(quem, vagaId);
        return ResponseEntity.ok(candidaturaService.solicitarEntrevista(quem, vagaId, talentoId));
    }

    /** Marca a entrevista com data e hora (obrigatório antes de aprovar). */
    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @PostMapping("/entrevista/agendar")
    public ResponseEntity<Map<String, Object>> agendar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                       @RequestBody Map<String, Object> body) {
        Integer vagaId = inteiro(body.get("vagaId"));
        Integer talentoId = inteiro(body.get("talentoId"));
        acessoVagaService.exigirAcesso(quem, vagaId);
        return ResponseEntity.ok(candidaturaService.agendarEntrevista(quem, vagaId, talentoId,
                dataHora(body.get("dataHora"))));
    }

    /** Aprova ou recusa: única forma de a candidatura sair de "em triagem". */
    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @PostMapping("/decisao")
    public ResponseEntity<Map<String, Object>> decidir(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                       @RequestBody Map<String, Object> body) {
        Integer vagaId = inteiro(body.get("vagaId"));
        Integer talentoId = inteiro(body.get("talentoId"));
        acessoVagaService.exigirAcesso(quem, vagaId);
        return ResponseEntity.ok(candidaturaService.decidir(quem, vagaId, talentoId,
                String.valueOf(body.getOrDefault("decisao", ""))));
    }

    private static Integer inteiro(Object v) {
        if (v instanceof Number n) return n.intValue();
        try {
            return Integer.valueOf(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe a vaga e o talento.");
        }
    }

    private static java.time.OffsetDateTime dataHora(Object v) {
        try {
            return java.time.OffsetDateTime.parse(String.valueOf(v));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Data e hora inválidas: use ISO-8601, por exemplo 2026-12-15T14:00:00-03:00.");
        }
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
