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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Serve a foto de perfil do talento. A imagem fica em arquivo (pasta de uploads) e o
 * banco guarda só a URL — nada de imagem gigante dentro do banco.
 */
@RestController
@RequestMapping("/api/fotos")
public class FotoController {

    private static final Pattern NOME_FOTO = Pattern.compile("(?:talento-)?([0-9]+)\\.(png|webp|jpe?g)");
    private final TalentoRepository talentoRepository;

    @Value("${verdehub.uploads:./uploads}")
    private String uploadDir;

    public FotoController(TalentoRepository talentoRepository) {
        this.talentoRepository = talentoRepository;
    }

    @GetMapping("/{arquivo}")
    public ResponseEntity<byte[]> ver(@PathVariable String arquivo) {
        Matcher matcher = NOME_FOTO.matcher(arquivo);
        if (!matcher.matches()) return ResponseEntity.notFound().build();
        Integer talentoId;
        try {
            talentoId = Integer.valueOf(matcher.group(1));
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
            String cabecalho = t.getFotoUrl().substring(0, virgula).toLowerCase();
            MediaType tipo = cabecalho.contains("image/png") ? MediaType.IMAGE_PNG
                    : cabecalho.contains("image/webp") ? MediaType.parseMediaType("image/webp")
                    : MediaType.IMAGE_JPEG;
            return ResponseEntity.ok().contentType(tipo).body(bytes);
        }

        try {
            String nomeArquivo = "talento-" + talentoId + "." + matcher.group(2);
            Path caminho = Paths.get(uploadDir).toAbsolutePath().resolve(nomeArquivo);
            if (!Files.exists(caminho)) return ResponseEntity.notFound().build();
            byte[] bytes = Files.readAllBytes(caminho);
            MediaType tipo = matcher.group(2).equals("png") ? MediaType.IMAGE_PNG
                    : matcher.group(2).equals("webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
            return ResponseEntity.ok().contentType(tipo).body(bytes);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
