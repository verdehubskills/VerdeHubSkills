package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.*;
import com.verdehubskills.api.service.PlataformaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PlataformaController {

    private final PlataformaService plataformaService;

    public PlataformaController(PlataformaService plataformaService) {
        this.plataformaService = plataformaService;
    }

    @GetMapping("/talentos/{id}")
    public ResponseEntity<TalentoPerfilDTO> buscarTalento(@PathVariable Integer id) {
        return ResponseEntity.ok(plataformaService.buscarPerfilTalento(id));
    }

    @GetMapping("/vagas")
    public ResponseEntity<List<VagaDTO>> listarVagas() {
        return ResponseEntity.ok(plataformaService.listarVagas());
    }

    @GetMapping("/ranking")
    public ResponseEntity<List<RankingItemDTO>> listarRanking(@RequestParam("vaga") Integer vagaId) {
        return ResponseEntity.ok(plataformaService.listarRanking(vagaId));
    }

    @GetMapping("/desafios")
    public ResponseEntity<List<DesafioDTO>> listarDesafios() {
        return ResponseEntity.ok(plataformaService.listarDesafios());
    }

    @PostMapping("/submissoes")
    public ResponseEntity<SubmissaoResponseDTO> criarSubmissao(@Valid @RequestBody SubmissaoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(plataformaService.registrarSubmissao(request));
    }

    @GetMapping("/vagas/{vagaId}/candidatos")
    public ResponseEntity<VagaCandidatosResponseDTO> listarCandidatos(@PathVariable Integer vagaId) {
        return ResponseEntity.ok(plataformaService.listarCandidatosVaga(vagaId));
    }

    @PostMapping("/recrutamento/solicitar-entrevista")
    public ResponseEntity<SolicitarEntrevistaResponseDTO> solicitarEntrevista(
            @Valid @RequestBody SolicitarEntrevistaRequestDTO request
    ) {
        return ResponseEntity.ok(plataformaService.solicitarEntrevista(request));
    }
}
