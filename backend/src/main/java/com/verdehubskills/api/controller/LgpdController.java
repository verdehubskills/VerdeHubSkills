package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.MeusDadosDTO;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.LgpdService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Direitos do titular da LGPD (art. 18). Cada endpoint age só sobre o próprio titular:
 * o id vem do token, nunca da URL.
 */
@RestController
@RequestMapping("/api/lgpd")
public class LgpdController {

    private final LgpdService lgpdService;

    public LgpdController(LgpdService lgpdService) {
        this.lgpdService = lgpdService;
    }

    /** Acesso e portabilidade: tudo o que a plataforma guarda sobre você. */
    @GetMapping("/meus-dados")
    public ResponseEntity<MeusDadosDTO> meusDados(@AuthenticationPrincipal UsuarioAutenticado quem) {
        return ResponseEntity.ok(lgpdService.meusDados(quem));
    }

    /** Revogação de consentimento (ex.: MARKETING). O consentimento dos termos fica registrado. */
    /** Registra a escolha de receber novidades (aceitar) ou não (recusar) — LGPD: vontade explícita. */
    @PostMapping("/consentimentos/marketing")
    public ResponseEntity<Map<String, Object>> decidirMarketing(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                                @RequestBody Map<String, Object> body) {
        boolean aceito = Boolean.parseBoolean(String.valueOf(body.getOrDefault("aceito", "false")));
        lgpdService.registrarEscolhaMarketing(quem, aceito);
        return ResponseEntity.ok(Map.of("sucesso", true, "aceito", aceito));
    }

    /**
     * Revogação: só do consentimento OPCIONAL (marketing). O aceite dos Termos de Uso e da
     * Política de Privacidade é condição para ter conta e NÃO pode ser revogado — quem não
     * quer mais esse tratamento exclui a conta (DELETE /api/lgpd/conta).
     */
    @PostMapping("/consentimentos/{finalidade}/revogar")
    public ResponseEntity<Map<String, Object>> revogar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                       @PathVariable String finalidade) {
        String f = finalidade == null ? "" : finalidade.toUpperCase();
        if (!"MARKETING".equals(f)) {
            throw new IllegalArgumentException(
                    "O aceite dos Termos de Uso e da Política de Privacidade não pode ser revogado: "
                    + "ele é condição para manter a conta. Para encerrar, exclua a conta em Meus dados.");
        }
        lgpdService.revogar(quem, f);
        return ResponseEntity.ok(Map.of("sucesso", true,
                "mensagem", "Consentimento revogado. O registro com a data fica guardado como prova."));
    }

    /** Eliminação dos dados pessoais (exclusão da conta). */
    @DeleteMapping("/conta")
    public ResponseEntity<Map<String, Object>> excluirConta(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                            @RequestBody com.verdehubskills.api.dto.ExclusaoContaDTO body) {
        return ResponseEntity.ok(lgpdService.excluirConta(quem, body.senha()));
    }
}
