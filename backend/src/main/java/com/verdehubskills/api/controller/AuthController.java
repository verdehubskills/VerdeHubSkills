package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.*;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO req) {
        return ResponseEntity.ok(authService.login(req));
    }

    /** Cadastro público: sempre TALENTO. Papel privilegiado só o admin concede. */
    @PostMapping("/cadastro")
    public ResponseEntity<LoginResponseDTO> cadastrar(@Valid @RequestBody CadastroTalentoRequestDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.cadastrarTalento(req));
    }

    @PostMapping("/cadastro/codigo")
    public ResponseEntity<Map<String, String>> solicitarCodigoCadastro(
            @Valid @RequestBody CodigoEmailRequestDTO req) {
        authService.solicitarCodigoCadastro(req.email());
        return ResponseEntity.ok(Map.of("mensagem",
                "Se o e-mail puder receber o código, você receberá uma mensagem válida por 10 minutos."));
    }

    @PostMapping("/trocar-senha/codigo")
    public ResponseEntity<Map<String, String>> solicitarCodigoTrocaSenha(
            @AuthenticationPrincipal UsuarioAutenticado quem) {
        authService.solicitarCodigoTrocaSenha(quem);
        return ResponseEntity.ok(Map.of("mensagem", "Se o e-mail puder receber o código, você receberá uma mensagem válida por 10 minutos."));
    }

    @PostMapping("/excluir-conta/codigo")
    public ResponseEntity<Map<String, String>> solicitarCodigoExclusaoConta(
            @AuthenticationPrincipal UsuarioAutenticado quem) {
        authService.solicitarCodigoExclusaoConta(quem);
        return ResponseEntity.ok(Map.of("mensagem", "Se o e-mail puder receber o código, você receberá uma mensagem válida por 10 minutos."));
    }

    @PostMapping("/trocar-senha")
    public ResponseEntity<LoginResponseDTO> trocarSenha(@AuthenticationPrincipal UsuarioAutenticado quem,
                                                        @Valid @RequestBody TrocarSenhaRequestDTO req) {
        return ResponseEntity.ok(authService.trocarSenha(quem, req));
    }

    /**
     * Encerra a sessão no cliente. O token JWT é stateless (sem sessão no servidor),
     * então o servidor só confirma; a lista de tokens revogados fica como evolução
     * futura, se o projeto precisar de logout forçado.
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("mensagem", "Sessão encerrada."));
    }

    @GetMapping("/eu")
    public ResponseEntity<Map<String, Object>> eu(@AuthenticationPrincipal UsuarioAutenticado quem) {
        return ResponseEntity.ok(Map.of(
                "usuarioId", quem.usuarioId(),
                "email", quem.email(),
                "papel", quem.papel(),
                "talentoId", quem.talentoId() == null ? 0 : quem.talentoId(),
                "recrutadorId", quem.recrutadorId() == null ? 0 : quem.recrutadorId(),
                "trocarSenha", quem.trocarSenha()
        ));
    }
}
