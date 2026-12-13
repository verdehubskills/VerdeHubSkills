package com.verdehubskills.api.service;

import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.exception.ResourceNotFoundException;
import com.verdehubskills.api.model.Candidatura;
import com.verdehubskills.api.model.Talento;
import com.verdehubskills.api.model.Vaga;
import com.verdehubskills.api.dto.AvaliacaoIaDTO;
import com.verdehubskills.api.model.TalentoCompetencia;
import com.verdehubskills.api.repository.CandidaturaRepository;
import com.verdehubskills.api.repository.TalentoCompetenciaRepository;
import com.verdehubskills.api.repository.TalentoRepository;
import com.verdehubskills.api.repository.VagaRepository;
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

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
                              VagaRepository vagaRepository,
                              TalentoRepository talentoRepository,
                              TalentoCompetenciaRepository talentoCompetenciaRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.vagaRepository = vagaRepository;
        this.talentoRepository = talentoRepository;
        this.talentoCompetenciaRepository = talentoCompetenciaRepository;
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
            throw new IllegalArgumentException("Você já se candidatou a esta vaga.");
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
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sucesso", true);
        m.put("candidaturaId", c.getId());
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

    /** Triagem: candidaturas de uma vaga, só código/cidade/XP — nunca nome ou foto. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> daVaga(Integer vagaId) {
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada."));
        return candidaturaRepository.findByVagaId(vagaId).stream().map(c -> {
            Talento t = talentoRepository.findById(c.getTalentoId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("candidaturaId", c.getId());
            m.put("talentoId", c.getTalentoId());
            m.put("codigo", t != null ? t.getCodigoAnonimo() : "");
            m.put("municipio", t != null ? t.getMunicipio() : "");
            m.put("xp", t != null && t.getNivelXp() != null ? t.getNivelXp() : 0);
            List<TalentoCompetencia> comps = t != null
                    ? talentoCompetenciaRepository.findByTalentoId(t.getId()) : List.of();
            double match = comps.stream().mapToInt(TalentoCompetencia::getProficiencia).average().orElse(0.0);
            m.put("match", Math.round(match * 10.0) / 10.0);
            m.put("aderencia", aderencia(comps, match));
            m.put("competencias", comps.stream()
                    .map(x -> Map.of("nome", x.getNomeCompetencia(), "proficiencia", x.getProficiencia()))
                    .toList());
            m.put("trilhasConcluidas", comps.size());
            m.put("ia", avaliacaoIa(comps, match, vagaId));
            m.put("status", statusExposto(c));
            m.put("data", c.getDataCandidatura() != null ? c.getDataCandidatura().toString() : "");
            return m;
        }).toList();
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
            m.put("municipio", v != null ? v.getMunicipio() : "");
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
