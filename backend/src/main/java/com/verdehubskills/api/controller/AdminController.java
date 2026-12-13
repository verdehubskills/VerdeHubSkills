package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.CriarRecrutadorRequestDTO;
import com.verdehubskills.api.dto.RecrutadorCriadoResponseDTO;
import com.verdehubskills.api.dto.UsuarioAdminDTO;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Painel do administrador. Só ADMIN entra: /api/admin/** está bloqueado no SecurityConfig
 * e cada método repete a regra, para não depender de uma configuração só.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AuthService authService;

    public AdminController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioAdminDTO>> listar(@AuthenticationPrincipal UsuarioAutenticado quem) {
        return ResponseEntity.ok(authService.listarUsuarios(quem));
    }

    /** Cria o login de recrutador para uma empresa. Não existe cadastro público de recrutador. */
    @PostMapping("/recrutadores")
    public ResponseEntity<RecrutadorCriadoResponseDTO> criarRecrutador(
            @AuthenticationPrincipal UsuarioAutenticado quem,
            @Valid @RequestBody CriarRecrutadorRequestDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.criarRecrutador(quem, req));
    }

    @PatchMapping("/usuarios/{id}/eliminar")
    public ResponseEntity<Map<String, Object>> eliminar(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                        @PathVariable Integer id) {
        authService.eliminarDefinitivamente(quem, id);
        return ResponseEntity.ok(Map.of("sucesso", true, "mensagem", "Conta eliminada definitivamente."));
    }

    @PatchMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioAdminDTO> definirAtivo(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                        @PathVariable Integer id,
                                                        @RequestBody Map<String, Object> body) {
        boolean ativo = Boolean.parseBoolean(String.valueOf(body.getOrDefault("ativo", "false")));
        return ResponseEntity.ok(authService.definirAtivo(quem, id, ativo));
    }
}
