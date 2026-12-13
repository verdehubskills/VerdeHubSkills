package com.verdehubskills.api.controller;

import com.verdehubskills.api.service.ValidacaoIaService;
import java.util.Map;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de IA do painel do talento: explicação do match e entrevista simulada. */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class IaController {

    private final ValidacaoIaService service;

    public IaController(ValidacaoIaService service) {
        this.service = service;
    }

    @PostMapping("/explicar-match")
    public Map<String, Object> explicarMatch(@RequestBody Map<String, Object> body) {
        return service.explicarMatch(body);
    }

    @PostMapping("/entrevista-simulada")
    public Map<String, Object> entrevistaSimulada(@RequestBody Map<String, Object> body) {
        return service.entrevistaSimulada(body);
    }
}
