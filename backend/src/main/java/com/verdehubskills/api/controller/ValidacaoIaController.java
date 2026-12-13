package com.verdehubskills.api.controller;

import com.verdehubskills.api.service.ValidacaoIaService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/validacao-ia")
@PreAuthorize("hasAnyRole('TALENTO','ADMIN')")
public class ValidacaoIaController {

    private final ValidacaoIaService service;

    public ValidacaoIaController(ValidacaoIaService service) {
        this.service = service;
    }

    @PostMapping
    public Map<String, Object> validar(@RequestBody Map<String, Object> body) {
        long desafioId = body.get("desafioId") instanceof Number n ? n.longValue() : 0L;
        return service.analisar(desafioId, String.valueOf(body.getOrDefault("resumo", "")),
                                String.valueOf(body.getOrDefault("urlEntrega", "")));
    }
}
