package com.verdehubskills.api.service;

import com.verdehubskills.api.dto.*;
import com.verdehubskills.api.exception.ResourceNotFoundException;
import com.verdehubskills.api.model.*;
import com.verdehubskills.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlataformaService {

    private final TalentoRepository talentoRepository;
    private final TalentoCompetenciaRepository talentoCompetenciaRepository;
    private final DesafioRepository desafioRepository;
    private final SubmissaoDesafioRepository submissaoDesafioRepository;
    private final VagaRepository vagaRepository;
    private final VagaCompetenciaRepository vagaCompetenciaRepository;
    private final RecrutadorRepository recrutadorRepository;
    private final SolicitacaoEntrevistaRepository solicitacaoEntrevistaRepository;
    private final TalentoTrilhaRepository talentoTrilhaRepository;
    private final ConsentimentoService consentimentoService;

    public PlataformaService(
            TalentoRepository talentoRepository,
            TalentoCompetenciaRepository talentoCompetenciaRepository,
            DesafioRepository desafioRepository,
            SubmissaoDesafioRepository submissaoDesafioRepository,
            VagaRepository vagaRepository,
            VagaCompetenciaRepository vagaCompetenciaRepository,
            RecrutadorRepository recrutadorRepository,
            SolicitacaoEntrevistaRepository solicitacaoEntrevistaRepository,
            TalentoTrilhaRepository talentoTrilhaRepository,
            ConsentimentoService consentimentoService
    ) {
        this.talentoRepository = talentoRepository;
        this.talentoCompetenciaRepository = talentoCompetenciaRepository;
        this.desafioRepository = desafioRepository;
        this.submissaoDesafioRepository = submissaoDesafioRepository;
        this.vagaRepository = vagaRepository;
        this.vagaCompetenciaRepository = vagaCompetenciaRepository;
        this.recrutadorRepository = recrutadorRepository;
        this.solicitacaoEntrevistaRepository = solicitacaoEntrevistaRepository;
        this.talentoTrilhaRepository = talentoTrilhaRepository;
        this.consentimentoService = consentimentoService;
    }

    public TalentoPerfilDTO buscarPerfilTalento(Integer id) {
        Talento talento = talentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado com id: " + id));

        List<CompetenciaDTO> competencias = talentoCompetenciaRepository.findByTalentoId(id)
                .stream()
                .map(tc -> new CompetenciaDTO(
                        tc.getId(),
                        tc.getNomeCompetencia(),
                        tc.getCategoria(),
                        tc.getProficiencia()
                ))
                .toList();

        List<Integer> trilhas = talentoTrilhaRepository.findByTalentoId(id).stream()
                .map(TalentoTrilha::getTrilhaId)
                .toList();

        List<SubmissaoDesafio> entregas = submissaoDesafioRepository.findByTalentoId(id);
        int aprovadas = (int) entregas.stream()
                .filter(x -> "APROVADO".equalsIgnoreCase(x.getStatus()))
                .count();

        return new TalentoPerfilDTO(
                talento.getId(),
                talento.getCodigoAnonimo(),
                talento.getMunicipio(),
                talento.getNivelXp() == null ? 0 : talento.getNivelXp(),
                talento.getNomeCompleto(),
                competencias,
                trilhas,
                entregas.size(),
                aprovadas,
                new CurriculoDTO(talento.getTituloProfissional(), talento.getResumo(),
                        talento.getExperiencias(), talento.getFormacao())
        );
    }

    /**
     * Credita o XP de uma entrega APROVADA e grava a competência comprovada.
     * Idempotente: a mesma submissão nunca credita XP duas vezes. Só quem aprova
     * (mentor/admin) chama este método — a entrega sozinha não sobe XP.
     */
    @Transactional
    public SubmissaoResponseDTO creditarXpDaAprovacao(Integer submissaoId, Integer proficiencia) {
        SubmissaoDesafio submissao = submissaoDesafioRepository.findById(submissaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Submissao nao encontrada: " + submissaoId));
        if (!"APROVADO".equalsIgnoreCase(submissao.getStatus())) {
            submissao.setStatus("APROVADO");
            submissao = submissaoDesafioRepository.save(submissao);
        }
        Talento talento = submissao.getTalento();
        Desafio desafio = submissao.getDesafio();
        int xpGanho = 0;
        String competenciaGravada = null;

        if (!Boolean.TRUE.equals(submissao.getXpCreditado())) {
            xpGanho = desafio.getXpRecompensa() == null ? 0 : desafio.getXpRecompensa();
            talento.setNivelXp((talento.getNivelXp() == null ? 0 : talento.getNivelXp()) + xpGanho);
            talentoRepository.save(talento);
            submissao.setXpCreditado(Boolean.TRUE);
            submissaoDesafioRepository.save(submissao);

            // Competência comprovada: a categoria da trilha do desafio, com a proficiência validada.
            if (desafio.getTrilha() != null) {
                String nome = desafio.getTrilha().getCategoria();
                int nota = proficiencia == null ? 80 : Math.max(0, Math.min(100, proficiencia));
                List<TalentoCompetencia> existentes = talentoCompetenciaRepository.findByTalentoId(talento.getId());
                TalentoCompetencia alvo = existentes.stream()
                        .filter(c -> c.getNomeCompetencia().equalsIgnoreCase(nome))
                        .findFirst().orElse(null);
                if (alvo == null) {
                    alvo = new TalentoCompetencia();
                    alvo.setTalento(talento);
                    alvo.setNomeCompetencia(nome);
                    alvo.setCategoria(nome);
                    alvo.setProficiencia(nota);
                } else {
                    // Cada nova aprovação na mesma competência puxa a nota para cima, sem passar de 100.
                    alvo.setProficiencia(Math.max(alvo.getProficiencia(), nota));
                }
                talentoCompetenciaRepository.save(alvo);
                competenciaGravada = nome;
                consentimentoService.auditar(null, "XP_CREDITADO",
                        "submissao " + submissao.getId() + " aprovada; " + xpGanho + " XP; competencia " + nome);

                if (!talentoTrilhaRepository.existsByTalentoIdAndTrilhaId(talento.getId(), desafio.getTrilha().getId())) {
                    TalentoTrilha tt = new TalentoTrilha();
                    tt.setTalentoId(talento.getId());
                    tt.setTrilhaId(desafio.getTrilha().getId());
                    tt.setConcluidaEm(OffsetDateTime.now());
                    talentoTrilhaRepository.save(tt);
                }
            }
        }

        return new SubmissaoResponseDTO(submissao.getId(), talento.getId(), desafio.getId(),
                submissao.getUrlEntrega(), submissao.getStatus(), submissao.getDataSubmissao(),
                xpGanho > 0 ? "Entrega aprovada: XP e competência gravados no seu perfil."
                        : "Esta entrega já tinha sido aprovada; o XP não é creditado de novo.",
                xpGanho, talento.getNivelXp(), competenciaGravada);
    }

    /** Currículo do próprio talento (LGPD: correção pelo titular). */
    @Transactional
    public CurriculoDTO salvarCurriculo(Integer talentoId, CurriculoDTO body) {
        if (talentoId == null) {
            throw new AcessoNegadoException("Só o talento tem currículo.");
        }
        Talento talento = talentoRepository.findById(talentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));
        talento.setTituloProfissional(limitar(body.tituloProfissional(), 150));
        talento.setResumo(limitar(body.resumo(), 2000));
        talento.setExperiencias(limitar(body.experiencias(), 2000));
        talento.setFormacao(limitar(body.formacao(), 2000));
        talentoRepository.save(talento);
        return new CurriculoDTO(talento.getTituloProfissional(), talento.getResumo(),
                talento.getExperiencias(), talento.getFormacao());
    }

    private static String limitar(String valor, int max) {
        if (valor == null) return null;
        String limpo = valor.trim();
        return limpo.length() > max ? limpo.substring(0, max) : limpo;
    }

    public List<VagaDTO> listarVagas() {
        return vagaRepository.findAll().stream()
                .filter(v -> v.getStatus() == null || "ATIVA".equalsIgnoreCase(v.getStatus()))
                .map(v -> new VagaDTO(
                        v.getId(),
                        v.getTituloCargo(),
                        v.getRecrutador() != null ? v.getRecrutador().getNomeEmpresa() : null,
                        v.getMunicipio(),
                        v.getModalidade(),
                        v.getStatus()
                )).toList();
    }

    public List<RankingItemDTO> listarRanking(Integer vagaId) {
        vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada com id: " + vagaId));
        List<Talento> talentos = talentoRepository.findAll();
        List<RankingItemDTO> ranking = new ArrayList<>();
        for (Talento talento : talentos) {
            List<TalentoCompetencia> comps = talentoCompetenciaRepository.findByTalentoId(talento.getId());
            double match = comps.stream().mapToInt(TalentoCompetencia::getProficiencia).average().orElse(0.0);
            ranking.add(new RankingItemDTO(0, talento.getCodigoAnonimo(), talento.getMunicipio(),
                    talento.getNivelXp(), Math.round(match * 10.0) / 10.0));
        }
        ranking.sort(Comparator.comparingDouble(RankingItemDTO::match).reversed());
        List<RankingItemDTO> finalRanking = new ArrayList<>();
        for (int i = 0; i < ranking.size(); i++) {
            RankingItemDTO item = ranking.get(i);
            finalRanking.add(new RankingItemDTO(i + 1, item.codigo(), item.municipio(), item.xp(), item.match()));
        }
        return finalRanking;
    }

    public List<DesafioDTO> listarDesafios() {
        List<SubmissaoDesafio> submissoes = submissaoDesafioRepository.findAll();
        Map<Integer, String> statusPorDesafio = new HashMap<>();
        for (SubmissaoDesafio s : submissoes) {
            if (s.getDesafio() != null) {
                statusPorDesafio.put(s.getDesafio().getId(), s.getStatus());
            }
        }

        return desafioRepository.findAllByOrderByIdAsc()
                .stream()
                .map(d -> new DesafioDTO(
                        d.getId(),
                        d.getTrilha() != null ? d.getTrilha().getId() : null,
                        d.getTitulo(),
                        d.getTrilha() != null ? d.getTrilha().getCategoria() : "GERAL",
                        d.getNivelDificuldade(),
                        d.getXpRecompensa(),
                        d.getDescricao(),
                        statusPorDesafio.getOrDefault(d.getId(), "PENDENTE")
                ))
                .toList();
    }

    @Transactional
    public SubmissaoResponseDTO registrarSubmissao(SubmissaoRequestDTO request) {
        Talento talento = talentoRepository.findById(request.talentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado com id: " + request.talentoId()));
        Desafio desafio = desafioRepository.findById(request.desafioId())
                .orElseThrow(() -> new ResourceNotFoundException("Desafio nao encontrado com id: " + request.desafioId()));

        SubmissaoDesafio submissao = new SubmissaoDesafio();
        submissao.setTalento(talento);
        submissao.setDesafio(desafio);
        submissao.setUrlEntrega(request.urlEntrega().trim());
        submissao.setStatus("PENDENTE");
        submissao.setDataSubmissao(OffsetDateTime.now());

        SubmissaoDesafio salva = submissaoDesafioRepository.save(submissao);

        return new SubmissaoResponseDTO(
                salva.getId(),
                talento.getId(),
                desafio.getId(),
                salva.getUrlEntrega(),
                salva.getStatus(),
                salva.getDataSubmissao(),
                "Entrega recebida. O XP só entra no seu perfil depois da validação do mentor.",
                0,
                talento.getNivelXp(),
                null
        );
    }

    public VagaCandidatosResponseDTO listarCandidatosVaga(Integer vagaId) {
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada com id: " + vagaId));

        List<VagaCompetencia> requisitos = vagaCompetenciaRepository.findByVagaId(vagaId);
        List<Talento> talentos = talentoRepository.findAll();

        List<CandidatoRankingDTO> candidatosCalculados = new ArrayList<>();
        int regionaisCount = 0;

        for (Talento t : talentos) {
            if (t.getMunicipio() != null &&
                (t.getMunicipio().toLowerCase().contains("canoas") || t.getMunicipio().toLowerCase().contains("esteio"))) {
                regionaisCount++;
            }

            List<TalentoCompetencia> comps = talentoCompetenciaRepository.findByTalentoId(t.getId());
            Map<String, Integer> proficienciaPorNome = comps.stream()
                    .collect(Collectors.toMap(
                            c -> c.getNomeCompetencia().toLowerCase().trim(),
                            TalentoCompetencia::getProficiencia,
                            Integer::max
                    ));

            double matchPercent;
            if (!requisitos.isEmpty()) {
                double pesoTotal = requisitos.stream().mapToDouble(VagaCompetencia::getPesoExigido).sum();
                double pontuacaoObtida = 0.0;
                for (VagaCompetencia req : requisitos) {
                    int prof = proficienciaPorNome.getOrDefault(req.getNomeCompetencia().toLowerCase().trim(), 0);
                    pontuacaoObtida += (prof / 100.0) * req.getPesoExigido();
                }
                matchPercent = pesoTotal > 0 ? (pontuacaoObtida / pesoTotal) * 100.0 : 0.0;
            } else {
                matchPercent = comps.stream().mapToInt(TalentoCompetencia::getProficiencia).average().orElse(0.0);
            }

            double arredondado = Math.round(matchPercent * 10.0) / 10.0;
            String badge;
            if (arredondado >= 85.0) {
                badge = "Alta Aderencia";
            } else if (arredondado >= 70.0) {
                badge = "Boa Aderencia";
            } else {
                badge = "Em Desenvolvimento";
            }

            candidatosCalculados.add(new CandidatoRankingDTO(
                    0,
                    t.getCodigoAnonimo(),
                    t.getMunicipio(),
                    arredondado,
                    badge,
                    false
            ));
        }

        candidatosCalculados.sort(Comparator.comparingDouble(CandidatoRankingDTO::percentualMatch).reversed());

        List<CandidatoRankingDTO> rankingFinal = new ArrayList<>();
        for (int i = 0; i < candidatosCalculados.size(); i++) {
            CandidatoRankingDTO item = candidatosCalculados.get(i);
            rankingFinal.add(new CandidatoRankingDTO(
                    i + 1,
                    item.codigoAnonimo(),
                    item.municipio(),
                    item.percentualMatch(),
                    item.statusBadge(),
                    item.dadosPessoaisLiberados()
            ));
        }

        double equidade = talentos.isEmpty() ? 0.0 : Math.round(((regionaisCount * 100.0) / talentos.size()) * 10.0) / 10.0;

        return new VagaCandidatosResponseDTO(
                vaga.getId(),
                vaga.getTituloCargo(),
                vaga.getMunicipio(),
                vaga.getModalidade(),
                rankingFinal.size(),
                equidade + "% Canoas / Esteio",
                rankingFinal
        );
    }

    @Transactional
    public SolicitarEntrevistaResponseDTO solicitarEntrevista(SolicitarEntrevistaRequestDTO request) {
        Vaga vaga = vagaRepository.findById(request.vagaId())
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada com id: " + request.vagaId()));

        Talento talento = talentoRepository.findByCodigoAnonimo(request.talentoCodigo().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado com codigo: " + request.talentoCodigo()));

        Recrutador recrutador = null;
        if (request.recrutadorId() != null) {
            recrutador = recrutadorRepository.findById(request.recrutadorId()).orElse(null);
        } else if (request.recrutadorEmpresa() != null && !request.recrutadorEmpresa().isBlank()) {
            recrutador = recrutadorRepository.findByNomeEmpresaIgnoreCase(request.recrutadorEmpresa().trim()).orElse(null);
        }
        if (recrutador == null && vaga.getRecrutador() != null) {
            recrutador = vaga.getRecrutador();
        }

        SolicitacaoEntrevista solicitacao = new SolicitacaoEntrevista();
        solicitacao.setVaga(vaga);
        solicitacao.setTalentoCodigo(talento.getCodigoAnonimo());
        solicitacao.setRecrutador(recrutador);
        solicitacao.setStatus("AGENDADA");
        solicitacao.setDataSolicitacao(OffsetDateTime.now());

        SolicitacaoEntrevista salva = solicitacaoEntrevistaRepository.save(solicitacao);

        return new SolicitarEntrevistaResponseDTO(
                true,
                salva.getId(),
                vaga.getId(),
                talento.getCodigoAnonimo(),
                talento.getNomeCompleto(),
                talento.getEmail(),
                talento.getMunicipio(),
                "Dados de contato liberados com sucesso para agendamento."
        );
    }
}
