package com.verdehubskills.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * IA dentro do VerdeHubSkills: pré-validação da entrega pelos critérios do desafio,
 * explicação do match e entrevista simulada.
 *
 * Com GEMINI_API_KEY no ambiente, chama o Gemini (gemini-3.5-flash-lite) e a IA lê o
 * conteúdo da entrega. Sem chave ou sem internet, cai para a regra por critérios:
 * palavra-chave sozinha nunca recomenda aprovação e link genérico vai para revisão.
 * A IA pontua, explica e recomenda; o mentor confirma a aprovação final e libera o XP.
 */
@Service
public class ValidacaoIaService {

    private static final Map<Long, List<String>> CRITERIOS = Map.of(
        101L, List.of("consumo", "kwh", "solar", "economia", "melhoria"),
        102L, List.of("impacto", "indicador", "ação", "prazo", "responsável"),
        103L, List.of("indicador", "gráfico", "média", "conclusão", "painel")
    );

    private static final Pattern URL_VALIDA = Pattern.compile("https?://[^\\s]+\\.[^\\s]+");
    private static final Pattern GITHUB_REPO = Pattern.compile("https?://github\\.com/([^/]+)/([^/#?]+)");
    private static final Pattern GITHUB_SEM_REPO = Pattern.compile("https?://github\\.com/[^/]+/?$");

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // ------------------------------------------------------------------ validação

    public Map<String, Object> analisar(long desafioId, String resumo, String urlEntrega) {
        Map<String, Object> regra = analisarPorCriterios(desafioId, resumo, urlEntrega);
        Map<String, Object> resultado = analisarComGemini(desafioId, resumo, urlEntrega);
        if (resultado == null) {
            resultado = regra;
        } else {
            // Critérios são conferidos por regra: a IA não inventa critério atendido.
            resultado.put("atendidos", regra.get("atendidos"));
            resultado.put("faltando", regra.get("faltando"));
            resultado.put("temNumero", regra.get("temNumero"));
            resultado.put("temLink", regra.get("temLink"));
        }

        Map<String, Object> link = analisarLink(urlEntrega, desafioId);
        resultado.put("linkAnalise", link);
        resultado.put("temLink", link.get("valido"));
        boolean linkInvalido = Boolean.FALSE.equals(link.get("valido"));
        boolean linkRevisar = Boolean.FALSE.equals(link.get("relevante"));
        if (linkInvalido || linkRevisar) {
            int teto = linkInvalido ? 49 : 59;
            int score = Math.min(((Number) resultado.get("score")).intValue(), teto);
            resultado.put("score", score);
            resultado.put("veredito", veredito(score));
            String feedback = String.valueOf(resultado.getOrDefault("feedback", ""));
            String motivo = String.valueOf(link.get("motivo"));
            if (!feedback.contains(motivo)) {
                resultado.put("feedback", (feedback + " " + motivo).trim());
            }
        }
        return resultado;
    }

    private Map<String, Object> analisarPorCriterios(long desafioId, String resumo, String urlEntrega) {
        String texto = semAcento(resumo == null ? "" : resumo.toLowerCase());
        List<String> criterios = CRITERIOS.getOrDefault(desafioId, List.of("indicador", "ação", "resultado", "prazo"));
        List<String> atendidos = criterios.stream().filter(c -> texto.contains(semAcento(c))).toList();
        List<String> faltando = criterios.stream().filter(c -> !atendidos.contains(c)).toList();
        boolean temNumero = texto.chars().anyMatch(Character::isDigit);
        boolean temLink = urlEntrega != null && URL_VALIDA.matcher(urlEntrega).matches();
        int score = (int) Math.round((double) atendidos.size() / criterios.size() * 60);
        score += texto.length() >= 120 ? 15 : texto.length() >= 60 ? 8 : 0;
        score += temNumero ? 15 : 0;
        score += temLink ? 10 : 0;
        score = Math.min(100, score);
        // Sem IA, estrutura com palavra-chave não recomenda aprovação:
        // critério obrigatório faltando limita a nota e quem decide é o mentor.
        if (!faltando.isEmpty()) {
            score = Math.min(score, 74);
        }
        if (atendidos.size() * 2 < criterios.size()) {
            score = Math.min(score, 49);
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("score", score);
        r.put("veredito", veredito(score));
        r.put("atendidos", atendidos);
        r.put("faltando", faltando);
        r.put("temNumero", temNumero);
        r.put("temLink", temLink);
        r.put("fonte", "critérios");
        r.put("feedback", faltando.isEmpty()
                ? "Todos os critérios do desafio foram evidenciados no resumo."
                : "Faltou evidenciar: " + String.join(", ", faltando) + ".");
        r.put("observacao", "A IA pré-valida pelos critérios do desafio; o mentor confirma a aprovação final.");
        return r;
    }

    private Map<String, Object> analisarComGemini(long desafioId, String resumo, String urlEntrega) {
        List<String> criterios = CRITERIOS.getOrDefault(desafioId,
                List.of("impacto", "indicador", "ação", "prazo", "responsável"));
        String prompt = "Você é o validador do VerdeHubSkills. Use linguagem neutra, sem presumir gênero. "
                + "Analise a entrega do desafio " + desafioId + " pelos critérios deste desafio: "
                + String.join(", ", criterios) + ", métrica numérica e link. Não cobre critérios de outros desafios. "
                + "Resumo do talento: " + resumo + " Link: " + urlEntrega + " "
                + "Responda SOMENTE JSON válido com score (0-100), veredito "
                + "(Recomendado para aprovação | Revisar antes de aprovar | Entrega incompleta), "
                + "atendidos (lista), faltando (lista), feedback (até 2 frases em português citando os problemas "
                + "concretos do texto, como unidades incompatíveis com o indicador, impacto que não é ambiental ou "
                + "ação que aumenta o impacto; se a entrega estiver boa, cite os pontos fortes).";
        JsonNode json = chamarGemini(prompt, 0.2);
        if (json == null || !json.has("score")) {
            return null;
        }
        Map<String, Object> r = new LinkedHashMap<>();
        int score = Math.max(0, Math.min(100, json.get("score").asInt()));
        r.put("score", score);
        r.put("veredito", json.hasNonNull("veredito") ? json.get("veredito").asText() : veredito(score));
        r.put("feedback", json.hasNonNull("feedback") ? json.get("feedback").asText() : "");
        r.put("fonte", "Gemini");
        r.put("observacao", "Pré-validação por IA (Gemini); o mentor confirma a aprovação final.");
        return r;
    }

    // ------------------------------------------------------------------ link

    /** Confere se o link é URL válida e, se for GitHub, se o repositório tem relação com o desafio. */
    public Map<String, Object> analisarLink(String url, long desafioId) {
        if (url == null || !URL_VALIDA.matcher(url).matches()) {
            return Map.of("valido", false, "relevante", false,
                    "motivo", "Link inválido: cole uma URL completa, por exemplo https://github.com/usuario/repositorio.");
        }
        String caminho = url.replaceFirst("https?://[^/]+", "").replaceAll("^/+|/+$", "");
        if (caminho.isEmpty()) {
            return Map.of("valido", true, "relevante", false,
                    "motivo", "Link genérico: cole o endereço direto da entrega (repositório, arquivo ou planilha), não a página inicial do site.");
        }
        if (GITHUB_SEM_REPO.matcher(url).matches()) {
            return Map.of("valido", true, "relevante", false,
                    "motivo", "Link do GitHub sem repositório: cole o endereço completo, por exemplo https://github.com/usuario/repositorio.");
        }
        Matcher m = GITHUB_REPO.matcher(url);
        if (!m.find()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("valido", true);
            r.put("relevante", null);
            r.put("motivo", "Link válido fora do GitHub; relevância conferida pelo mentor.");
            return r;
        }
        String owner = m.group(1);
        String repo = m.group(2).replaceAll("\\.git$", "");
        String textoRepo = repo.toLowerCase();
        try {
            JsonNode dados = getJson("https://api.github.com/repos/" + owner + "/" + repo);
            textoRepo += " " + dados.path("description").asText("").toLowerCase();
            HttpRequest readmeReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.github.com/repos/" + owner + "/" + repo + "/readme"))
                    .header("Accept", "application/vnd.github.raw")
                    .header("User-Agent", "VerdeHubSkills")
                    .timeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<String> readme = http.send(readmeReq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (readme.statusCode() == 200) {
                String corpo = readme.body().toLowerCase();
                textoRepo += " " + corpo.substring(0, Math.min(4000, corpo.length()));
            }
        } catch (Exception e) {
            return Map.of("valido", true, "relevante", false,
                    "motivo", "Repositório do GitHub não encontrado ou inacessível. Confira o link.");
        }
        List<String> palavras = new ArrayList<>(CRITERIOS.getOrDefault(desafioId, List.of()));
        palavras.addAll(List.of("verde", "sustent", "esg", "energia", "solar", "impacto", "ambiente",
                "residuo", "consumo", "indicador"));
        String textoLimpo = semAcento(textoRepo);
        List<String> achadas = palavras.stream().filter(p -> textoLimpo.contains(semAcento(p))).toList();
        if (achadas.size() >= 2) {
            return Map.of("valido", true, "relevante", true,
                    "motivo", "Repositório relacionado ao desafio ("
                            + String.join(", ", achadas.subList(0, Math.min(4, achadas.size()))) + ").");
        }
        return Map.of("valido", true, "relevante", false,
                "motivo", "O repositório do link não parece relacionado ao tema do desafio. Envie o link da entrega correta.");
    }

    // ------------------------------------------------------------------ match e entrevista

    public Map<String, Object> explicarMatch(Map<String, Object> body) {
        String prompt = "Explique em português, linguagem neutra sem presumir gênero, em 3 frases, por que este "
                + "talento combina com a vaga e qual a próxima trilha. "
                + "Talento " + body.get("codigo") + ", competências validadas " + body.get("competencias")
                + ", trilhas concluídas " + body.get("trilhasConcluidas") + ", vaga " + body.get("vaga")
                + ", aderência " + body.get("aderencia") + "%, próxima trilha sugerida " + body.get("proximaTrilha")
                + ". Responda SOMENTE JSON com explicacao.";
        JsonNode json = chamarGemini(prompt, 0.3);
        if (json != null && json.hasNonNull("explicacao")) {
            return Map.of("fonte", "Gemini", "explicacao", json.get("explicacao").asText());
        }
        Object comps = body.get("competencias");
        String compsTxt = comps instanceof List<?> lista
                ? String.join(", ", lista.stream().map(String::valueOf).toList())
                : String.valueOf(comps);
        return Map.of("fonte", "critérios", "explicacao",
                "Você combina com " + body.get("vaga") + " (" + body.get("aderencia")
                        + "% de aderência) pelas competências validadas " + compsTxt + " e "
                        + body.get("trilhasConcluidas") + " trilhas concluídas. Próxima trilha: "
                        + body.get("proximaTrilha") + ".");
    }

    public Map<String, Object> entrevistaSimulada(Map<String, Object> body) {
        String vaga = String.valueOf(body.getOrDefault("vaga", ""));
        String prompt = "Gere 3 perguntas de entrevista em português, linguagem neutra, para a vaga " + vaga
                + ", ligadas a competências comprovadas por entrega prática. "
                + "Responda SOMENTE JSON com perguntas (lista de 3).";
        JsonNode json = chamarGemini(prompt, 0.3);
        if (json != null && json.has("perguntas") && json.get("perguntas").isArray()) {
            List<String> perguntas = new ArrayList<>();
            json.get("perguntas").forEach(p -> perguntas.add(p.asText()));
            if (!perguntas.isEmpty()) {
                return Map.of("fonte", "Gemini", "perguntas", perguntas);
            }
        }
        return Map.of("fonte", "critérios", "perguntas", List.of(
                "Como você aplicaria suas competências na vaga de " + vaga + "?",
                "Descreva uma entrega prática com métrica e resultado.",
                "Qual trilha faria a seguir para aumentar seu match?"));
    }

    // ------------------------------------------------------------------ Gemini

    /** Chama o Gemini se GEMINI_API_KEY estiver no ambiente. Sem chave ou com erro, retorna null. */
    private JsonNode chamarGemini(String prompt, double temperatura) {
        String chave = System.getenv("GEMINI_API_KEY");
        if (chave == null || chave.isBlank()) {
            return null;
        }
        try {
            Map<String, Object> corpo = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                    "generationConfig", Map.of("responseMimeType", "application/json", "temperature", temperatura));
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", chave.trim())
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(corpo), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() != 200) {
                return null;
            }
            String texto = mapper.readTree(resp.body())
                    .path("candidates").path(0).path("content").path("parts").path(0).path("text").asText(null);
            return texto == null ? null : mapper.readTree(texto);
        } catch (Exception e) {
            return null;
        }
    }

    private JsonNode getJson(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "VerdeHubSkills")
                .timeout(Duration.ofSeconds(10))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + resp.statusCode());
        }
        return mapper.readTree(resp.body());
    }

    private String veredito(int score) {
        return score >= 75 ? "Recomendado para aprovação"
                : score >= 50 ? "Revisar antes de aprovar" : "Entrega incompleta";
    }

    private String semAcento(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
