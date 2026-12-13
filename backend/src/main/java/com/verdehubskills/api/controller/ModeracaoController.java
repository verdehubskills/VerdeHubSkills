package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.PerfilCompletoDTO;
import com.verdehubskills.api.service.PlataformaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Moderação de perfis. O admin precisa ver o perfil completo (inclusive foto e textos)
 * para avaliar se o talento cumpre os requisitos e se há conteúdo ofensivo ou foto indevida.
 * Só ADMIN entra aqui; cada acesso fica registrado na auditoria.
 */
@RestController
@RequestMapping("/api/moderacao")
@PreAuthorize("hasRole('ADMIN')")
public class ModeracaoController {

    private final PlataformaService plataformaService;

    public ModeracaoController(PlataformaService plataformaService) {
        this.plataformaService = plataformaService;
    }

    @GetMapping("/perfis")
    public ResponseEntity<List<PerfilCompletoDTO>> fila() {
        return ResponseEntity.ok(plataformaService.filaModeracao());
    }

    @GetMapping("/perfis/{id}")
    public ResponseEntity<PerfilCompletoDTO> ver(@PathVariable Integer id) {
        return ResponseEntity.ok(plataformaService.perfilCompleto(id));
    }

    @PatchMapping("/perfis/{id}")
    public ResponseEntity<PerfilCompletoDTO> decidir(@PathVariable Integer id,
                                                     @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(plataformaService.moderar(id, body.get("status"), body.get("motivo")));
    }
}
