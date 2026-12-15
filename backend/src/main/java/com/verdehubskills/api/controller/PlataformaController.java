package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.*;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.AcessoVagaService;
import com.verdehubskills.api.service.PlataformaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PlataformaController {

    private final PlataformaService plataformaService;
    private final AcessoVagaService acessoVagaService;

    public PlataformaController(PlataformaService plataformaService, AcessoVagaService acessoVagaService) {
        this.plataformaService = plataformaService;
        this.acessoVagaService = acessoVagaService;
    }

    /**
     * Perfil do talento: o próprio talento ou o ADMIN. Os ids numéricos do seed são
     * perfis de demonstração e ficam visíveis para o admin para a apresentação funcionar.
     */
    @GetMapping("/talentos/{id}")
    public ResponseEntity<TalentoPerfilDTO> buscarTalento(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                          @PathVariable Integer id) {
        if (quem == null) {
            throw new com.verdehubskills.api.exception.AcessoNegadoException("Autenticação necessária.");
        }
        boolean dono = quem.talentoId() != null && quem.talentoId().equals(id);
        if (!quem.isAdmin() && !dono) {
            throw new com.verdehubskills.api.exception.AcessoNegadoException("Você só pode ver o seu próprio perfil.");
        }
        return ResponseEntity.ok(plataformaService.buscarPerfilTalento(id));
    }

    /** Números da plataforma para a tela inicial: contas reais + base de demonstração. */
    @GetMapping("/estatisticas")
    public ResponseEntity<java.util.Map<String, Object>> estatisticas() {
        return ResponseEntity.ok(plataformaService.estatisticas());
    }

    @GetMapping("/vagas")
    public ResponseEntity<List<VagaDTO>> listarVagas() {
        return ResponseEntity.ok(plataformaService.listarVagas());
    }

    @PreAuthorize("hasRole('RECRUTADOR')")
    @PostMapping("/vagas")
    public ResponseEntity<VagaDTO> criarVaga(@AuthenticationPrincipal UsuarioAutenticado quem,
                                             @Valid @RequestBody CriarVagaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(plataformaService.criarVaga(quem, request));
    }

    /** Triagem às cegas: só o recrutador dono da vaga (ou o ADMIN). Nunca devolve nome. */
    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @GetMapping("/ranking")
    public ResponseEntity<List<RankingItemDTO>> listarRanking(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                              @RequestParam("vaga") Integer vagaId) {
        acessoVagaService.exigirAcesso(quem, vagaId);
        return ResponseEntity.ok(plataformaService.listarRanking(vagaId));
    }

    @GetMapping("/desafios")
    public ResponseEntity<List<DesafioDTO>> listarDesafios() {
        return ResponseEntity.ok(plataformaService.listarDesafios());
    }

    @GetMapping("/trilhas")
    public ResponseEntity<List<TrilhaDTO>> listarTrilhas() {
        return ResponseEntity.ok(plataformaService.listarTrilhas());
    }

    /** Só TALENTO entrega desafio, e só em nome do próprio perfil. */
    @PreAuthorize("hasRole('TALENTO')")
    @PostMapping("/submissoes")
    public ResponseEntity<SubmissaoResponseDTO> criarSubmissao(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                               @Valid @RequestBody SubmissaoRequestDTO request) {
        if (quem == null || quem.talentoId() == null) {
            throw new com.verdehubskills.api.exception.AcessoNegadoException(
                    "Só uma conta de talento pode enviar desafios.");
        }
        SubmissaoRequestDTO propriaEntrega = new SubmissaoRequestDTO(
                quem.talentoId(), request.desafioId(), request.urlEntrega(), request.resumo());
        return ResponseEntity.status(HttpStatus.CREATED).body(plataformaService.registrarSubmissao(propriaEntrega));
    }

    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @GetMapping("/vagas/{vagaId}/candidatos")
    public ResponseEntity<VagaCandidatosResponseDTO> listarCandidatos(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                                     @PathVariable Integer vagaId) {
        acessoVagaService.exigirAcesso(quem, vagaId);
        return ResponseEntity.ok(plataformaService.listarCandidatosVaga(vagaId));
    }

    @PreAuthorize("hasAnyRole('RECRUTADOR','ADMIN')")
    @PostMapping("/recrutamento/solicitar-entrevista")
    public ResponseEntity<SolicitarEntrevistaResponseDTO> solicitarEntrevista(
            @AuthenticationPrincipal UsuarioAutenticado quem,
            @Valid @RequestBody SolicitarEntrevistaRequestDTO request
    ) {
        acessoVagaService.exigirAcesso(quem, request.vagaId());
        // O recrutador que solicita é o do token, nunca o que o cliente mandar no corpo.
        Integer recrutadorId = quem != null && quem.isRecrutador() ? quem.recrutadorId() : request.recrutadorId();
        return ResponseEntity.ok(plataformaService.solicitarEntrevista(
                new SolicitarEntrevistaRequestDTO(request.vagaId(), request.talentoCodigo(),
                        recrutadorId, request.recrutadorEmpresa())));
    }
}
