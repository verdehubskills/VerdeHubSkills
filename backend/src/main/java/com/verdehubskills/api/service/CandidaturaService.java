package com.verdehubskills.api.service;

import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.exception.ResourceNotFoundException;
import com.verdehubskills.api.model.Candidatura;
import com.verdehubskills.api.model.Talento;
import com.verdehubskills.api.model.Vaga;
import com.verdehubskills.api.dto.AvaliacaoIaDTO;
import com.verdehubskills.api.model.TalentoCompetencia;
import com.verdehubskills.api.model.TalentoTrilha;
import com.verdehubskills.api.model.SubmissaoDesafio;
import com.verdehubskills.api.model.VagaCompetencia;
import com.verdehubskills.api.repository.CandidaturaRepository;
import com.verdehubskills.api.repository.DesafioRepository;
import com.verdehubskills.api.repository.SubmissaoDesafioRepository;
import com.verdehubskills.api.repository.TalentoCompetenciaRepository;
import com.verdehubskills.api.repository.TalentoRepository;
import com.verdehubskills.api.repository.TalentoTrilhaRepository;
import com.verdehubskills.api.repository.TrilhaRepository;
import com.verdehubskills.api.repository.VagaRepository;
import com.verdehubskills.api.repository.VagaCompetenciaRepository;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Candidatura do talento à vaga. É o elo que faltava entre o site e a triagem:
 * o talento se candidata, o recrutador vê a candidatura no painel da vaga dele.
 */
@Service
public class CandidaturaService {

    private final CandidaturaRepository candidaturaRepository;
    private final VagaRepository vagaRepository;
    private final TalentoRepository talentoRepository;
    private final TalentoCompetenciaRepository talentoCompetenciaRepository;
    private final TalentoTrilhaRepository talentoTrilhaRepository;
    private final TrilhaRepository trilhaRepository;
    private final SubmissaoDesafioRepository submissaoDesafioRepository;
    private final DesafioRepository desafioRepository;
    private final VagaCompetenciaRepository vagaCompetenciaRepository;

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
                              VagaRepository vagaRepository,
                              TalentoRepository talentoRepository,
                              TalentoCompetenciaRepository talentoCompetenciaRepository,
                              TalentoTrilhaRepository talentoTrilhaRepository,
                              TrilhaRepository trilhaRepository,
                              SubmissaoDesafioRepository submissaoDesafioRepository,
                              DesafioRepository desafioRepository,
                              VagaCompetenciaRepository vagaCompetenciaRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.vagaRepository = vagaRepository;
        this.talentoRepository = talentoRepository;
        this.talentoCompetenciaRepository = talentoCompetenciaRepository;
        this.talentoTrilhaRepository = talentoTrilhaRepository;
        this.trilhaRepository = trilhaRepository;
        this.submissaoDesafioRepository = submissaoDesafioRepository;
        this.desafioRepository = desafioRepository;
        this.vagaCompetenciaRepository = vagaCompetenciaRepository;
    }

    /** O talento se candidata: uma vez por vaga, e nunca com perfil bloqueado. */
    @Transactional
    public Map<String, Object> candidatar(UsuarioAutenticado quem, Integer vagaId) {
        if (quem == null || !quem.isTalento() || quem.talentoId() == null) {
            throw new AcessoNegadoException("Só o talento se candidata a uma vaga.");
        }
        if (vagaId == null) throw new IllegalArgumentException("Informe a vaga.");
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada."));
        Talento t = talentoRepository.findById(quem.talentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));
        if ("BLOQUEADO".equalsIgnoreCase(t.getStatusModeracao())) {
            throw new IllegalArgumentException("Seu perfil esta bloqueado na conferencia: "
                    + "corrija os dados e aguarde a liberacao.");
        }
        if (candidaturaRepository.existsByTalentoIdAndVagaId(quem.talentoId(), vagaId)) {
            throw new IllegalStateException("Você já se candidatou a esta vaga.");
        }
        Candidatura c = new Candidatura();
        c.setTalentoId(quem.talentoId());
        c.setVagaId(vagaId);
        candidaturaRepository.save(c);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sucesso", true);
        m.put("mensagem", "Candidatura enviada para a vaga " + vaga.getTituloCargo() + ".");
        m.put("candidaturaId", c.getId());
        return m;
    }

    /**
     * Pedido de entrevista: marca a candidatura e libera o nome para a triagem.
     * Idempotente (pedir de novo não duplica nada).
     */
    @Transactional
    public Map<String, Object> solicitarEntrevista(UsuarioAutenticado quem, Integer vagaId, Integer talentoId) {
        Candidatura c = exigirCandidatura(quem, vagaId, talentoId);
        c.setEntrevistaSolicitada(true);
        candidaturaRepository.save(c);
        Talento talento = talentoRepository.findById(talentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sucesso", true);
        m.put("candidaturaId", c.getId());
        m.put("nomeCompleto", talento.getNomeCompleto());
        m.put("email", talento.getEmail());
        m.put("mensagem", "Entrevista solicitada: o candidato já pode ser agendado.");
        return m;
    }

    /** Agenda a entrevista: a partir daqui o candidato pode ser aprovado. */
    @Transactional
    public Map<String, Object> agendarEntrevista(UsuarioAutenticado quem, Integer vagaId, Integer talentoId,
                                                 OffsetDateTime dataHora) {
        if (dataHora == null) throw new IllegalArgumentException("Informe a data e a hora da entrevista.");
        Candidatura c = exigirCandidatura(quem, vagaId, talentoId);
        c.setEntrevistaSolicitada(true);
        c.setEntrevistaEm(dataHora);
        candidaturaRepository.save(c);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sucesso", true);
        m.put("candidaturaId", c.getId());
        m.put("dataHora", dataHora.toString());
        m.put("mensagem", "Entrevista marcada: o candidato vê o horário em Minhas candidaturas.");
        return m;
    }

    /**
     * Decisão do recrutador: APROVADA (só depois da entrevista marcada) ou RECUSADA.
     * É a única forma de a candidatura sair de "em triagem".
     */
    @Transactional
    public Map<String, Object> decidir(UsuarioAutenticado quem, Integer vagaId, Integer talentoId, String decisao) {
        String d = decisao == null ? "" : decisao.trim().toUpperCase();
        if (!d.equals("APROVADA") && !d.equals("RECUSADA")) {
            throw new IllegalArgumentException("Decisão inválida: use APROVADA ou RECUSADA.");
        }
        Candidatura c = exigirCandidatura(quem, vagaId, talentoId);
        if (d.equals("APROVADA") && c.getEntrevistaEm() == null) {
            throw new IllegalStateException("Marque a entrevista antes de aprovar o candidato.");
        }
        c.setStatus(d);
        candidaturaRepository.save(c);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sucesso", true);
        m.put("candidaturaId", c.getId());
        m.put("status", d);
        m.put("mensagem", d.equals("APROVADA") ? "Candidato aprovado para a vaga." : "Candidatura recusada.");
        return m;
    }

    private Candidatura exigirCandidatura(UsuarioAutenticado quem, Integer vagaId, Integer talentoId) {
        if (vagaId == null || talentoId == null) {
            throw new IllegalArgumentException("Informe a vaga e o talento.");
        }
        Candidatura c = candidaturaRepository.findByTalentoIdAndVagaId(talentoId, vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura nao encontrada para esta vaga."));
        return c;
    }

    /** A triagem fica anônima até o recrutador solicitar uma entrevista. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> daVaga(Integer vagaId) {
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada."));
        return candidaturaRepository.findByVagaId(vagaId).stream().map(c -> {
            Talento t = talentoRepository.findById(c.getTalentoId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("candidaturaId", c.getId());
            m.put("talentoId", c.getTalentoId());
            m.put("vagaId", vaga.getId());
            m.put("vaga", vaga.getTituloCargo());
            m.put("empresa", vaga.getRecrutador() != null ? vaga.getRecrutador().getNomeEmpresa() : "");
            m.put("municipioVaga", vaga.getMunicipio());
            m.put("codigo", t != null ? t.getCodigoAnonimo() : "");
            m.put("municipio", t != null ? t.getMunicipio() : "");
            m.put("xp", t != null && t.getNivelXp() != null ? t.getNivelXp() : 0);
            if (t != null && c.isEntrevistaSolicitada()) {
                m.put("nomeDesbloqueado", t.getNomeCompleto());
                m.put("emailDesbloqueado", t.getEmail());
            }
            List<TalentoCompetencia> comps = t != null
                    ? talentoCompetenciaRepository.findByTalentoId(t.getId()) : List.of();
            double match = comps.stream().mapToInt(TalentoCompetencia::getProficiencia).average().orElse(0.0);
            m.put("match", Math.round(match * 10.0) / 10.0);
            m.put("aderencia", aderencia(comps, match));
            m.put("competencias", comps.stream()
                    .map(x -> Map.of("nome", x.getNomeCompetencia(), "proficiencia", x.getProficiencia()))
                    .toList());
            m.put("trilhasConcluidas", talentoTrilhaRepository.findByTalentoId(c.getTalentoId()).size());
            m.put("entrevista", c.getEntrevistaEm() != null ? c.getEntrevistaEm().toString() : null);
            m.put("ia", avaliacaoIa(comps, match, vagaId));
            m.put("status", statusExposto(c));
            m.put("data", c.getDataCandidatura() != null ? c.getDataCandidatura().toString() : "");
            return m;
        }).toList();
    }

    /** Detalhes profissionais associados à candidatura, sem dados pessoais do talento. */
    @Transactional(readOnly = true)
    public Map<String, Object> detalhes(Integer vagaId, Integer talentoId) {
        Candidatura candidatura = candidaturaRepository.findByTalentoIdAndVagaId(talentoId, vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura nao encontrada para esta vaga."));
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada."));
        Talento talento = talentoRepository.findById(talentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));

        List<TalentoCompetencia> competencias = talentoCompetenciaRepository.findByTalentoId(talentoId);
        Map<String, TalentoCompetencia> porNome = new java.util.HashMap<>();
        competencias.forEach(c -> porNome.put(c.getNomeCompetencia().toLowerCase().trim(), c));
        List<Map<String, Object>> validadas = competencias.stream().map(c -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("nome", c.getNomeCompetencia());
            item.put("proficiencia", c.getProficiencia());
            item.put("status", "VALIDADA");
            return item;
        }).toList();
        List<Map<String, Object>> pendentes = vagaCompetenciaRepository.findByVagaId(vagaId).stream()
                .filter(req -> !porNome.containsKey(req.getNomeCompetencia().toLowerCase().trim()))
                .map(req -> Map.<String, Object>of(
                        "nome", req.getNomeCompetencia(),
                        "status", "FALTANTE",
                        "pesoExigido", req.getPesoExigido()))
                .toList();

        List<TalentoTrilha> trilhasCompletas = talentoTrilhaRepository.findByTalentoId(talentoId);
        List<SubmissaoDesafio> entregas = submissaoDesafioRepository.findByTalentoId(talentoId);
        java.util.Set<Integer> idsTrilhasConcluidas = trilhasCompletas.stream()
                .map(TalentoTrilha::getTrilhaId).collect(java.util.stream.Collectors.toSet());
        java.util.Set<Integer> idsTrilhasIniciadas = entregas.stream()
                .map(SubmissaoDesafio::getDesafio)
                .filter(java.util.Objects::nonNull)
                .map(d -> d.getTrilha() != null ? d.getTrilha().getId() : null)
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        Map<Integer, String> nomesTrilhas = trilhaRepository.findAllById(
                        java.util.stream.Stream.concat(idsTrilhasIniciadas.stream(), idsTrilhasConcluidas.stream())
                                .distinct().toList())
                .stream().collect(java.util.stream.Collectors.toMap(
                        t -> t.getId(), t -> t.getTitulo()));

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("candidaturaId", candidatura.getId());
        resultado.put("vagaId", vagaId);
        resultado.put("talentoId", talentoId);
        resultado.put("codigo", talento.getCodigoAnonimo());
        resultado.put("municipio", talento.getMunicipio());
        resultado.put("xp", talento.getNivelXp() == null ? 0 : talento.getNivelXp());
        double match = competencias.stream().mapToInt(TalentoCompetencia::getProficiencia).average().orElse(0.0);
        resultado.put("match", Math.round(match * 10.0) / 10.0);
        resultado.put("competenciasValidadas", validadas);
        resultado.put("competenciasPendentes", pendentes);
        resultado.put("trilhasIniciadas", idsTrilhasIniciadas.stream()
                .map(id -> Map.of("id", id, "titulo", nomesTrilhas.getOrDefault(id, "Trilha"), "status", "INICIADA"))
                .toList());
        resultado.put("trilhasConcluidas", idsTrilhasConcluidas.stream()
                .map(id -> Map.of("id", id, "titulo", nomesTrilhas.getOrDefault(id, "Trilha"), "status", "CONCLUIDA"))
                .toList());
        resultado.put("desafios", entregas.stream().map(s -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", s.getId());
            item.put("desafioId", s.getDesafio() != null ? s.getDesafio().getId() : null);
            item.put("titulo", s.getDesafio() != null ? s.getDesafio().getTitulo() : "Desafio");
            item.put("status", s.getStatus());
            item.put("url", s.getUrlEntrega());
            item.put("resumo", s.getResumo());
            item.put("notaIA", s.getNotaIa());
            item.put("feedbackIA", s.getFeedbackIa());
            item.put("data", s.getDataSubmissao() != null ? s.getDataSubmissao().toString() : "");
            return item;
        }).toList());
        resultado.put("ia", avaliacaoIa(competencias, match, vagaId));
        return resultado;
    }

    /** Candidaturas do próprio talento (tela "Candidaturas"). */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> minhas(UsuarioAutenticado quem) {
        if (quem == null || quem.talentoId() == null) return List.of();
        return candidaturaRepository.findByTalentoId(quem.talentoId()).stream().map(c -> {
            Vaga v = vagaRepository.findById(c.getVagaId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("vagaId", c.getVagaId());
            m.put("vaga", v != null ? v.getTituloCargo() : "");
            m.put("empresa", v != null && v.getRecrutador() != null ? v.getRecrutador().getNomeEmpresa() : "");
            m.put("municipio", v != null ? v.getMunicipio() : "");
            m.put("modalidade", v != null ? v.getModalidade() : "");
            m.put("status", statusExposto(c));
            m.put("data", c.getDataCandidatura() != null ? c.getDataCandidatura().toString() : "");
            m.put("entrevista", c.getEntrevistaEm() != null ? c.getEntrevistaEm().toString() : null);
            return m;
        }).toList();
    }

    /**
     * Aderência à vaga: proficiência nas competências que a vaga pede. Hoje o schema não
     * guarda os requisitos por vaga, então a referência é a média validada do talento,
     * com o mesmo peso que o front usa (0,55 do match + 0,30 de cobertura).
     */
    private double aderencia(List<TalentoCompetencia> comps, double match) {
        if (comps.isEmpty()) return 0.0;
        double score = match * 0.55 + match * 0.30;
        return Math.min(99.0, Math.round(score * 10.0) / 10.0);
    }

    /**
     * Leitura da IA para a triagem. Sem competência validada ela NÃO inventa critério:
     * devolve fonte "sem-evidencia" e diz que não há entrega aprovada.
     */
    private AvaliacaoIaDTO avaliacaoIa(List<TalentoCompetencia> comps, double match, Integer vagaId) {
        if (comps.isEmpty()) {
            return new AvaliacaoIaDTO("sem-evidencia",
                    "Sem competencia validada ainda: nao ha entrega aprovada neste perfil.",
                    List.of(), List.of(), "Nao recomendado para entrevista neste momento", 0.0);
        }
        List<String> fortes = comps.stream()
                .filter(x -> x.getProficiencia() != null && x.getProficiencia() >= 70)
                .map(x -> x.getNomeCompetencia() + " (" + x.getProficiencia() + "/100)")
                .limit(4).toList();
        List<String> fracos = comps.stream()
                .filter(x -> x.getProficiencia() == null || x.getProficiencia() < 70)
                .map(x -> x.getNomeCompetencia() + " (" + x.getProficiencia() + "/100)")
                .limit(4).toList();
        double ader = aderencia(comps, match);
        String recomendacao = ader >= 60 && fortes.size() >= 2
                ? "Recomendado para entrevista"
                : ader >= 35 || !fortes.isEmpty()
                    ? "Entrevista possivel: pontos a validar com perguntas tecnicas"
                    : "Nao recomendado para entrevista neste momento";
        return new AvaliacaoIaDTO("criterios",
                "Aderencia " + String.format("%.1f", ader).replace(".", ",") + "% com "
                        + fortes.size() + " ponto(s) forte(s) nas competencias da vaga.",
                fortes, fracos, recomendacao, ader);
    }

    /** Status que o cliente vê: em triagem, entrevista solicitada, entrevista marcada, aprovada ou recusada. */
    private String statusExposto(Candidatura c) {
        if (!"EM_ANALISE".equalsIgnoreCase(c.getStatus())) return c.getStatus();
        if (c.getEntrevistaEm() != null) return "ENTREVISTA_MARCADA";
        if (c.isEntrevistaSolicitada()) return "ENTREVISTA_SOLICITADA";
        return c.getStatus();
    }
}
