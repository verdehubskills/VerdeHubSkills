package com.verdehubskills.api.service;

import com.verdehubskills.api.dto.*;
import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.exception.ResourceNotFoundException;
import com.verdehubskills.api.model.*;
import com.verdehubskills.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.format.DateTimeParseException;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlataformaService {

    /** Idade mínima da plataforma (mesma regra do front e do mock): 16 anos completos. */
    static final int IDADE_MINIMA = 16;

    private final TalentoRepository talentoRepository;
    private final TalentoCompetenciaRepository talentoCompetenciaRepository;
    private final DesafioRepository desafioRepository;
    private final SubmissaoDesafioRepository submissaoDesafioRepository;
    private final VagaRepository vagaRepository;
    private final VagaCompetenciaRepository vagaCompetenciaRepository;
    private final RecrutadorRepository recrutadorRepository;
    private final SolicitacaoEntrevistaRepository solicitacaoEntrevistaRepository;
    private final TalentoTrilhaRepository talentoTrilhaRepository;
    private final com.verdehubskills.api.repository.TrilhaRepository trilhaRepository;
    private final com.verdehubskills.api.repository.CandidaturaRepository candidaturaRepository;
    private final ConsentimentoService consentimentoService;
    private final UsuarioRepository usuarioRepository;
    private final ValidacaoIaService validacaoIaService;

    @org.springframework.beans.factory.annotation.Value("${verdehub.uploads:./uploads}")
    private String uploadDir;

    @org.springframework.beans.factory.annotation.Value("${verdehub.demo-mode:true}")
    private boolean demoMode;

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
            com.verdehubskills.api.repository.TrilhaRepository trilhaRepository,
            com.verdehubskills.api.repository.CandidaturaRepository candidaturaRepository,
            ConsentimentoService consentimentoService,
            UsuarioRepository usuarioRepository,
            ValidacaoIaService validacaoIaService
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
        this.trilhaRepository = trilhaRepository;
        this.candidaturaRepository = candidaturaRepository;
        this.consentimentoService = consentimentoService;
        this.usuarioRepository = usuarioRepository;
        this.validacaoIaService = validacaoIaService;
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
    public SubmissaoResponseDTO creditarXpDaAprovacao(
            UsuarioAutenticado quem, Integer submissaoId, Integer proficiencia) {
        SubmissaoDesafio submissao = submissaoDesafioRepository.findById(submissaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Submissao nao encontrada: " + submissaoId));
        exigirAcessoAEntrega(quem, submissao);
        if ("REPROVADO".equalsIgnoreCase(submissao.getStatus())) {
            throw new IllegalStateException("Uma entrega reprovada não pode ser aprovada. O talento deve enviar outra entrega.");
        }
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
                xpGanho, talento.getNivelXp(), competenciaGravada, analiseSalva(submissao));
    }

    @Transactional
    public SubmissaoResponseDTO reprovarEntrega(UsuarioAutenticado quem, Integer submissaoId) {
        SubmissaoDesafio submissao = submissaoDesafioRepository.findById(submissaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Submissao nao encontrada: " + submissaoId));
        exigirAcessoAEntrega(quem, submissao);
        if (Boolean.TRUE.equals(submissao.getXpCreditado())
                || "APROVADO".equalsIgnoreCase(submissao.getStatus())) {
            throw new IllegalStateException("Uma entrega aprovada não pode ser reprovada.");
        }
        submissao.setStatus("REPROVADO");
        submissaoDesafioRepository.save(submissao);
        Talento talento = submissao.getTalento();
        return new SubmissaoResponseDTO(submissao.getId(), talento.getId(), submissao.getDesafio().getId(),
                submissao.getUrlEntrega(), submissao.getStatus(), submissao.getDataSubmissao(),
                "Entrega reprovada. O talento pode enviar uma nova entrega.", 0,
                talento.getNivelXp(), null, analiseSalva(submissao));
    }

    private Map<String, Object> analiseSalva(SubmissaoDesafio submissao) {
        Map<String, Object> analise = new LinkedHashMap<>();
        if (submissao.getNotaIa() != null) analise.put("score", submissao.getNotaIa());
        if (submissao.getFeedbackIa() != null) analise.put("feedback", submissao.getFeedbackIa());
        return analise;
    }

    private void exigirAcessoAEntrega(UsuarioAutenticado quem, SubmissaoDesafio submissao) {
        if (quem == null) {
            throw new AcessoNegadoException("Autenticação necessária.");
        }
        if (quem.isAdmin()) return;
        if (!quem.isRecrutador() || quem.recrutadorId() == null
                || !temCandidaturaEmVagaDoRecrutador(submissao.getTalento().getId(), quem.recrutadorId())) {
            throw new AcessoNegadoException("Esta entrega não pertence a uma candidatura das suas vagas.");
        }
    }

    private boolean temCandidaturaEmVagaDoRecrutador(Integer talentoId, Integer recrutadorId) {
        return candidaturaRepository.findByTalentoId(talentoId).stream()
                .map(candidatura -> vagaRepository.findById(candidatura.getVagaId()).orElse(null))
                .filter(Objects::nonNull)
                .anyMatch(vaga -> vaga.getRecrutador() != null
                        && recrutadorId.equals(vaga.getRecrutador().getId()));
    }

    /** Perfil completo do próprio talento (dados pessoais + currículo + moderação). */
    @Transactional(readOnly = true)
    public PerfilCompletoDTO perfilCompleto(Integer talentoId) {
        if (talentoId == null) throw new AcessoNegadoException("Só o talento tem perfil de candidato.");
        Talento t = talentoRepository.findById(talentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));
        List<CompetenciaDTO> comps = talentoCompetenciaRepository.findByTalentoId(talentoId).stream()
                .map(tc -> new CompetenciaDTO(tc.getId(), tc.getNomeCompetencia(), tc.getCategoria(), tc.getProficiencia()))
                .toList();
        List<Integer> trilhas = talentoTrilhaRepository.findByTalentoId(talentoId).stream()
                .map(TalentoTrilha::getTrilhaId).toList();
        List<SubmissaoDesafio> entregas = submissaoDesafioRepository.findByTalentoId(talentoId);
        int aprovadas = (int) entregas.stream().filter(x -> "APROVADO".equalsIgnoreCase(x.getStatus())).count();
        CurriculoDTO cur = new CurriculoDTO(t.getTituloProfissional(), t.getResumo(), t.getExperiencias(), t.getFormacao());
        return new PerfilCompletoDTO(t.getId(), t.getCodigoAnonimo(), t.getNomeCompleto(), t.getEmail(),
                t.getCep(), t.getLogradouro(), t.getNumero(), t.getComplemento(), t.getBairro(),
                t.getMunicipio(), t.getEstado(), t.getTelefone(), t.getDataNascimento(), t.getGenero(),
                t.getDisponibilidade(), t.getAreaProfissional(), t.getFotoUrl(),
                t.getNivelXp() == null ? 0 : t.getNivelXp(), percentualCurriculo(cur), cur, comps, trilhas,
                entregas.size(), aprovadas, t.getStatusModeracao(), t.getMotivoModeracao());
    }

    /**
     * Foto enviada pelo talento: a imagem vai para a pasta de uploads e o banco guarda só a
     * URL servida por /api/fotos/{id}. Data URL antigo continua aceito e é convertido.
     */
    private String salvarFoto(Integer talentoId, String foto) {
        if (foto == null) return null;
        String valor = foto.trim();
        if (valor.isEmpty()) return null;
        if (!valor.startsWith("data:image/")) return limitar(valor, 900000);
        int virgula = valor.indexOf(',');
        if (virgula < 0) return null;
        String cabecalho = valor.substring(5, valor.indexOf(';'));
        String extensao = cabecalho.contains("png") ? "png" : cabecalho.contains("webp") ? "webp" : "jpg";
        try {
            byte[] bytes = java.util.Base64.getDecoder().decode(valor.substring(virgula + 1));
            java.nio.file.Path pasta = java.nio.file.Paths.get(uploadDir).toAbsolutePath();
            java.nio.file.Files.createDirectories(pasta);
            String nome = "talento-" + talentoId + "." + extensao;
            java.nio.file.Files.write(pasta.resolve(nome), bytes);
            return "/api/fotos/" + talentoId + "." + extensao;
        } catch (Exception e) {
            return null;
        }
    }

    private static int percentualCurriculo(CurriculoDTO c) {
        String[] campos = {c.tituloProfissional(), c.resumo(), c.experiencias(), c.formacao()};
        int preenchidos = 0;
        for (String campo : campos) if (campo != null && !campo.isBlank()) preenchidos++;
        return Math.round(preenchidos * 100f / campos.length);
    }

    /** Atualiza o perfil do próprio talento. Cada campo é opcional; o que vier é gravado. */
    @Transactional
    public PerfilCompletoDTO salvarPerfilCompleto(Integer talentoId, MeuPerfilRequestDTO body) {
        if (talentoId == null) throw new AcessoNegadoException("Só o talento tem perfil de candidato.");
        Talento t = talentoRepository.findById(talentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));
        if (body.nome() != null) t.setNomeCompleto(limitar(body.nome(), 150));
        if (body.email() != null) t.setEmail(limitar(body.email(), 150));
        t.setCep(limitar(body.cep(), 9));
        t.setLogradouro(limitar(body.logradouro(), 120));
        t.setNumero(limitar(body.numero(), 20));
        t.setComplemento(limitar(body.complemento(), 120));
        t.setBairro(limitar(body.bairro(), 80));
        if (body.municipio() != null) t.setMunicipio(limitar(body.municipio(), 100));
        t.setEstado(limitar(body.estado(), 2));
        t.setTelefone(limitar(body.telefone(), 40));
        validarNascimento(body.dataNascimento());
        t.setDataNascimento(limitar(body.dataNascimento(), 10));
        t.setGenero(limitar(body.genero(), 20));
        t.setDisponibilidade(limitar(body.disponibilidade(), 60));
        t.setAreaProfissional(limitar(body.areaProfissional(), 80));
        t.setFotoUrl(salvarFoto(t.getId(), body.fotoUrl()));
        if (body.tituloProfissional() != null) t.setTituloProfissional(limitar(body.tituloProfissional(), 150));
        if (body.resumo() != null) t.setResumo(limitar(body.resumo(), 2000));
        if (body.experiencias() != null) t.setExperiencias(limitar(body.experiencias(), 2000));
        if (body.formacao() != null) t.setFormacao(limitar(body.formacao(), 2000));
        // Perfil editado volta para a fila de conferência do admin.
        // Editar o próprio perfil não derruba a aprovação: moderação é decisão do admin.
        talentoRepository.save(t);
        return perfilCompleto(talentoId);
    }

    /** Entregas do próprio talento: usadas nas notificações (aprovada / em análise). */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> minhasEntregas(UsuarioAutenticado quem) {
        if (quem == null || quem.talentoId() == null) return List.of();
        return submissaoDesafioRepository.findByTalentoId(quem.talentoId()).stream()
                .map(s -> {
                    Map<String, Object> m = new java.util.LinkedHashMap<>();
                    m.put("id", s.getId());
                    m.put("desafioId", s.getDesafio() != null ? s.getDesafio().getId() : null);
                    m.put("desafio", s.getDesafio() != null ? s.getDesafio().getTitulo() : "");
                    m.put("status", s.getStatus());
                    m.put("url", s.getUrlEntrega());
                    m.put("resumo", s.getResumo());
                    m.put("notaIA", s.getNotaIa());
                    m.put("feedbackIA", s.getFeedbackIa());
                    m.put("xpGanho", Boolean.TRUE.equals(s.getXpCreditado()) && s.getDesafio() != null
                            ? s.getDesafio().getXpRecompensa() : 0);
                    m.put("data", s.getDataSubmissao() != null ? s.getDataSubmissao().toString() : "");
                    return m;
                })
                .toList();
    }

    /** Fila do admin ou do recrutador dono da vaga a que o talento se candidatou. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> submissoesPendentes(UsuarioAutenticado quem) {
        if (quem == null || (!quem.isAdmin() && !quem.isRecrutador())) {
            throw new AcessoNegadoException("Apenas admin ou recrutador pode revisar entregas.");
        }
        return submissaoDesafioRepository.findAll().stream()
                .filter(s -> "PENDENTE".equalsIgnoreCase(s.getStatus())
                        && !Boolean.TRUE.equals(s.getXpCreditado()))
                .filter(s -> quem.isAdmin()
                        || (quem.recrutadorId() != null
                        && temCandidaturaEmVagaDoRecrutador(s.getTalento().getId(), quem.recrutadorId())))
                .map(s -> {
                    Map<String, Object> m = new java.util.LinkedHashMap<>();
                    m.put("id", s.getId());
                    m.put("talentoId", s.getTalento() != null ? s.getTalento().getId() : null);
                    m.put("codigo", s.getTalento() != null ? s.getTalento().getCodigoAnonimo() : "");
                    m.put("desafioId", s.getDesafio() != null ? s.getDesafio().getId() : null);
                    m.put("desafio", s.getDesafio() != null ? s.getDesafio().getTitulo() : "");
                    m.put("url", s.getUrlEntrega());
                    m.put("resumo", s.getResumo());
                    m.put("status", s.getStatus());
                    m.put("xp", s.getDesafio() != null ? s.getDesafio().getXpRecompensa() : 0);
                    m.put("data", s.getDataSubmissao() != null ? s.getDataSubmissao().toString() : "");
                    return m;
                })
                .toList();
    }

    /** Moderação: o admin confere conteúdo ofensivo e foto indevida antes de liberar o perfil. */
    @Transactional
    public PerfilCompletoDTO moderar(Integer talentoId, String status, String motivo) {
        Talento t = talentoRepository.findById(talentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado."));
        String novo = status == null ? "PENDENTE" : status.trim().toUpperCase();
        if (!List.of("PENDENTE", "APROVADO", "BLOQUEADO").contains(novo)) {
            throw new IllegalArgumentException("Status de moderação inválido: use PENDENTE, APROVADO ou BLOQUEADO.");
        }
        t.setStatusModeracao(novo);
        t.setMotivoModeracao(limitar(motivo, 255));
        talentoRepository.save(t);
        consentimentoService.auditar(null, "MODERACAO_PERFIL", "talento " + talentoId + " -> " + novo);
        return perfilCompleto(talentoId);
    }

    /**
     * Fila de moderação para o admin: contas de verdade com conteúdo a conferir.
     * Os talentos de demonstração (seed) ficam de fora — eles não têm foto nem texto do titular.
     */
    @Transactional(readOnly = true)
    public List<PerfilCompletoDTO> filaModeracao() {
        List<PerfilCompletoDTO> fila = new ArrayList<>();
        for (Usuario u : usuarioRepository.findByPapelAndTalentoIdIsNotNull(Usuario.PAPEL_TALENTO)) {
            Talento t = talentoRepository.findById(u.getTalentoId()).orElse(null);
            if (t == null) continue;
            String st = t.getStatusModeracao() == null ? "PENDENTE" : t.getStatusModeracao();
            if (!"APROVADO".equalsIgnoreCase(st)) fila.add(perfilCompleto(t.getId()));
        }
        return fila;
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

    /** Contagem pública, com os dados de demonstração apenas no perfil demo. */
    @Transactional(readOnly = true)
    public Map<String, Object> estatisticas() {
        java.util.Set<Integer> idsTalentosDemo = demoMode
                ? talentoRepository.findAll().stream()
                .filter(t -> t.getEmail() != null && t.getEmail().endsWith("@exemplo.verdehubskills"))
                .map(Talento::getId)
                .collect(java.util.stream.Collectors.toSet())
                : java.util.Set.of();
        long reais = usuarioRepository.findByPapelAndTalentoIdIsNotNull(Usuario.PAPEL_TALENTO).stream()
                .filter(u -> Boolean.TRUE.equals(u.getAtivo()))
                .filter(u -> !Boolean.TRUE.equals(u.getExclusaoSolicitada()))
                .filter(u -> !idsTalentosDemo.contains(u.getTalentoId()))
                .count();
        Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("reais", reais);
        m.put("vagas", vagaRepository.count());
        m.put("trilhas", trilhaRepository.count());
        int ficticios = demoMode ? 100 : 0;
        m.put("talentos", reais + ficticios);
        m.put("ficticios", ficticios);
        m.put("demonstracao", demoMode);
        return m;
    }

    @Transactional(readOnly = true)
    public List<VagaDTO> listarVagas() {
        return vagaRepository.findAll().stream()
                .filter(v -> v.getStatus() == null || "ATIVA".equalsIgnoreCase(v.getStatus()))
                .map(this::vagaDTO)
                .toList();
    }

    private VagaDTO vagaDTO(Vaga vaga) {
        List<CompetenciaVagaDTO> competencias = vagaCompetenciaRepository.findByVagaId(vaga.getId())
                .stream()
                .map(c -> new CompetenciaVagaDTO(c.getNomeCompetencia(), c.getPesoExigido()))
                .toList();
        Recrutador recrutador = vaga.getRecrutador();
        return new VagaDTO(
                vaga.getId(),
                vaga.getTituloCargo(),
                recrutador != null ? recrutador.getNomeEmpresa() : null,
                vaga.getMunicipio(),
                vaga.getModalidade(),
                vaga.getStatus(),
                recrutador != null ? recrutador.getId() : null,
                vaga.getDescricao(),
                competencias,
                vaga.getFaixaSalarial(),
                vaga.getTipoContrato(),
                vaga.getJornada(),
                vaga.getBeneficios(),
                vaga.getPrazoCandidatura()
        );
    }

    @Transactional
    public VagaDTO criarVaga(UsuarioAutenticado quem, CriarVagaRequestDTO request) {
        if (quem == null || !quem.isRecrutador() || quem.recrutadorId() == null) {
            throw new AcessoNegadoException("Somente o recrutador autenticado pode publicar uma vaga.");
        }
        Recrutador recrutador = recrutadorRepository.findById(quem.recrutadorId())
                .orElseThrow(() -> new ResourceNotFoundException("Empresa recrutadora não encontrada."));
        String modalidade = request.modalidade().trim().toLowerCase(Locale.ROOT);
        if (!List.of("presencial", "híbrido", "hibrido", "remoto").contains(modalidade)) {
            throw new IllegalArgumentException("Modalidade inválida: use presencial, híbrido ou remoto.");
        }
        if ("hibrido".equals(modalidade)) modalidade = "híbrido";

        Vaga vaga = new Vaga();
        vaga.setRecrutador(recrutador);
        vaga.setTituloCargo(request.titulo().trim());
        vaga.setMunicipio(request.municipio().trim());
        vaga.setModalidade(modalidade);
        vaga.setStatus("ATIVA");
        vaga.setDescricao(request.descricao().trim());
        vaga.setFaixaSalarial(valorOpcional(request.faixaSalarial()));
        vaga.setTipoContrato(valorOpcional(request.tipoContrato()));
        vaga.setJornada(valorOpcional(request.jornada()));
        vaga.setBeneficios(valorOpcional(request.beneficios()));
        vaga.setPrazoCandidatura(request.prazoCandidatura());
        vaga = vagaRepository.save(vaga);
        Set<String> competenciasRegistradas = new HashSet<>();
        for (CompetenciaVagaRequestDTO competencia : request.competenciasExigidas()) {
            String nome = competencia.nome().trim();
            if (!competenciasRegistradas.add(nome.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Não repita competências exigidas na mesma vaga.");
            }
            VagaCompetencia requisito = new VagaCompetencia();
            requisito.setVaga(vaga);
            requisito.setNomeCompetencia(nome);
            requisito.setPesoExigido(competencia.peso());
            vagaCompetenciaRepository.save(requisito);
        }
        return vagaDTO(vaga);
    }

    private String valorOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public List<RankingItemDTO> listarRanking(Integer vagaId) {
        vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga nao encontrada com id: " + vagaId));
        List<Talento> talentos = talentoRepository.findAll();
        List<RankingItemDTO> ranking = new ArrayList<>();
        for (Talento talento : talentos) {
            List<TalentoCompetencia> comps = talentoCompetenciaRepository.findByTalentoId(talento.getId());
            double match = comps.stream().mapToInt(TalentoCompetencia::getProficiencia).average().orElse(0.0);
            boolean candidatou = candidaturaRepository.existsByTalentoIdAndVagaId(talento.getId(), vagaId);
            List<CompetenciaDTO> competencias = comps.stream()
                    .map(c -> new CompetenciaDTO(c.getId(), c.getNomeCompetencia(), c.getCategoria(),
                            c.getProficiencia()))
                    .toList();
            int trilhasConcluidas = talentoTrilhaRepository.findByTalentoId(talento.getId()).size();
            ranking.add(new RankingItemDTO(0, talento.getCodigoAnonimo(), talento.getMunicipio(),
                    talento.getNivelXp(), Math.round(match * 10.0) / 10.0, talento.getId(), candidatou,
                    0.0, competencias, trilhasConcluidas, null));
        }
        ranking.sort(Comparator.comparingDouble(RankingItemDTO::match).reversed()
                .thenComparing(Comparator.comparingInt(RankingItemDTO::trilhasConcluidas).reversed()));
        List<RankingItemDTO> finalRanking = new ArrayList<>();
        for (int i = 0; i < ranking.size(); i++) {
            RankingItemDTO item = ranking.get(i);
            finalRanking.add(new RankingItemDTO(i + 1, item.codigo(), item.municipio(), item.xp(),
                    item.match(), item.talentoId(), item.candidatou(), item.aderencia(),
                    item.competencias(), item.trilhasConcluidas(), item.ia()));
        }
        return finalRanking;
    }

    public List<DesafioDTO> listarDesafios() {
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
                        "PENDENTE"
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TrilhaDTO> listarTrilhas() {
        return trilhaRepository.findAll().stream()
                .sorted(Comparator.comparing(Trilha::getId))
                .map(trilha -> new TrilhaDTO(trilha.getId(), trilha.getTitulo(), trilha.getCategoria()))
                .toList();
    }

    @Transactional
    public SubmissaoResponseDTO registrarSubmissao(SubmissaoRequestDTO request) {
        Talento talento = talentoRepository.findById(request.talentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Talento nao encontrado com id: " + request.talentoId()));
        Desafio desafio = desafioRepository.findById(request.desafioId())
                .orElseThrow(() -> new ResourceNotFoundException("Desafio nao encontrado com id: " + request.desafioId()));

        Map<String, Object> analise = validacaoIaService.analisar(
                desafio.getId(), request.resumo(), request.urlEntrega());
        SubmissaoDesafio submissao = new SubmissaoDesafio();
        submissao.setTalento(talento);
        submissao.setDesafio(desafio);
        submissao.setUrlEntrega(request.urlEntrega().trim());
        submissao.setResumo(request.resumo() == null ? "" : limitar(request.resumo(), 5000));
        submissao.setNotaIa(analise.get("score") instanceof Number score ? score.intValue() : null);
        submissao.setFeedbackIa(String.valueOf(analise.getOrDefault("feedback", "")));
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
                "Entrega recebida. O XP entra no seu perfil depois da validação.",
                0,
                talento.getNivelXp(),
                null,
                analise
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

    /**
     * Data de nascimento é opcional, mas quando vem precisa ser real e a pessoa precisa ter
     * 16 anos completos. Formato: AAAA-MM-DD. Vale para o servidor, não só para a tela.
     */
    static void validarNascimento(String dataNascimento) {
        if (dataNascimento == null || dataNascimento.isBlank()) return;
        LocalDate nascimento;
        try {
            nascimento = LocalDate.parse(dataNascimento.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data de nascimento invalida: use AAAA-MM-DD.");
        }
        if (nascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento nao pode estar no futuro.");
        }
        if (Period.between(nascimento, LocalDate.now()).getYears() < IDADE_MINIMA) {
            throw new IllegalArgumentException("E preciso ter pelo menos " + IDADE_MINIMA + " anos para usar a plataforma.");
        }
    }
}
