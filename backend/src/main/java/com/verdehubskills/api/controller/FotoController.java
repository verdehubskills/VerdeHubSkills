package com.verdehubskills.api.controller;

import com.verdehubskills.api.model.Talento;
import com.verdehubskills.api.repository.TalentoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

/**
 * Serve a foto de perfil do talento. A imagem fica em arquivo (pasta de uploads) e o
 * banco guarda só a URL — nada de imagem gigante dentro do banco.
 */
@RestController
@RequestMapping("/api/fotos")
public class FotoController {

    private final TalentoRepository talentoRepository;

    @Value("${verdehub.uploads:./uploads}")
    private String uploadDir;

    public FotoController(TalentoRepository talentoRepository) {
        this.talentoRepository = talentoRepository;
    }

    @GetMapping("/{arquivo}")
    public ResponseEntity<byte[]> ver(@PathVariable String arquivo) {
        String id = arquivo.replaceAll("\\.[a-z]+$", "");
        Integer talentoId;
        try {
            talentoId = Integer.valueOf(id);
        } catch (NumberFormatException e) {
            return ResponseEntity.notFound().build();
        }
        Talento t = talentoRepository.findById(talentoId).orElse(null);
        if (t == null || t.getFotoUrl() == null) return ResponseEntity.notFound().build();

        // Data URL antigo: devolve a imagem direto.
        if (t.getFotoUrl().startsWith("data:image/")) {
            int virgula = t.getFotoUrl().indexOf(',');
            if (virgula < 0) return ResponseEntity.notFound().build();
            byte[] bytes = Base64.getDecoder().decode(t.getFotoUrl().substring(virgula + 1));
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(bytes);
        }

        try {
            Path caminho = Paths.get(uploadDir).toAbsolutePath().resolve(arquivo);
            if (!Files.exists(caminho)) return ResponseEntity.notFound().build();
            byte[] bytes = Files.readAllBytes(caminho);
            MediaType tipo = arquivo.endsWith(".png") ? MediaType.IMAGE_PNG
                    : arquivo.endsWith(".webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
            return ResponseEntity.ok().contentType(tipo).body(bytes);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
