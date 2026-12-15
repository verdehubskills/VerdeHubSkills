package com.verdehubskills.api.service;

import com.verdehubskills.api.dto.*;
import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.exception.ResourceNotFoundException;
import com.verdehubskills.api.model.*;
import com.verdehubskills.api.repository.*;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Direitos do titular (LGPD, Lei 13.709/2018).
 *  - acesso e portabilidade: GET /api/lgpd/meus-dados devolve tudo o que é do titular;
 *  - correção: PATCH /api/lgpd/curriculo;
 *  - revogação de consentimento: POST /api/lgpd/consentimentos/{finalidade}/revogar;
 *  - eliminação: DELETE /api/lgpd/conta anonimiza os dados pessoais e apaga o login,
 *    mantendo apenas o histórico agregado (XP, competência, trilha), sem identificar ninguém.
 * Toda ação relevante vai para a trilha de auditoria (art. 37).
 */
@Service
public class LgpdService {

    private final UsuarioRepository usuarioRepository;
    private final TalentoRepository talentoRepository;
    private final TalentoCompetenciaRepository competenciaRepository;
    private final TalentoTrilhaRepository trilhaRepository;
    private final SubmissaoDesafioRepository submissaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final ConsentimentoService consentimentoService;
    private final EmailVerificationService emailVerificationService;

    public LgpdService(UsuarioRepository usuarioRepository,
                       TalentoRepository talentoRepository,
                       TalentoCompetenciaRepository competenciaRepository,
                       TalentoTrilhaRepository trilhaRepository,
                       SubmissaoDesafioRepository submissaoRepository,
                       PasswordEncoder passwordEncoder,
                       ConsentimentoService consentimentoService,
                       EmailVerificationService emailVerificationService) {
        this.usuarioRepository = usuarioRepository;
        this.talentoRepository = talentoRepository;
        this.competenciaRepository = competenciaRepository;
        this.trilhaRepository = trilhaRepository;
        this.submissaoRepository = submissaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.consentimentoService = consentimentoService;
        this.emailVerificationService = emailVerificationService;
    }

    @Transactional
    public MeusDadosDTO meusDados(UsuarioAutenticado quem) {
        Usuario usuario = usuarioRepository.findById(quem.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));

        String nome = null, municipio = null, codigo = null;
        Integer xp = 0;
        List<String> competencias = new ArrayList<>();
        List<Integer> trilhas = new ArrayList<>();
        CurriculoDTO curriculo = null;
        // O titular vê TUDO o que a plataforma guarda dele (LGPD, art. 18, II).
        Map<String, Object> perfil = new LinkedHashMap<>();

        if (usuario.getTalentoId() != null) {
            Talento t = talentoRepository.findById(usuario.getTalentoId()).orElse(null);
            if (t != null) {
                nome = t.getNomeCompleto();
                municipio = t.getMunicipio();
                codigo = t.getCodigoAnonimo();
                xp = t.getNivelXp() == null ? 0 : t.getNivelXp();
                competencias = competenciaRepository.findByTalentoId(t.getId()).stream()
                        .map(c -> c.getNomeCompetencia() + " (" + c.getProficiencia() + ")")
                        .toList();
                trilhas = trilhaRepository.findByTalentoId(t.getId()).stream()
                        .map(TalentoTrilha::getTrilhaId).toList();
                curriculo = new CurriculoDTO(t.getTituloProfissional(), t.getResumo(),
                        t.getExperiencias(), t.getFormacao());
                perfil.put("nome", t.getNomeCompleto());
                perfil.put("email", t.getEmail());
                perfil.put("telefone", t.getTelefone());
                perfil.put("dataNascimento", t.getDataNascimento());
                perfil.put("genero", t.getGenero());
                perfil.put("cep", t.getCep());
                perfil.put("logradouro", t.getLogradouro());
                perfil.put("numero", t.getNumero());
                perfil.put("complemento", t.getComplemento());
                perfil.put("bairro", t.getBairro());
                perfil.put("municipio", t.getMunicipio());
                perfil.put("estado", t.getEstado());
                perfil.put("disponibilidade", t.getDisponibilidade());
                perfil.put("areaProfissional", t.getAreaProfissional());
                perfil.put("statusModeracao", t.getStatusModeracao());
                perfil.put("motivoModeracao", t.getMotivoModeracao());
            }
        }

        List<Map<String, Object>> consents = new ArrayList<>();
        for (Consentimento c : consentimentoService.listar(usuario.getId())) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("finalidade", c.getFinalidade());
            item.put("versao", c.getVersaoDocumento());
            item.put("aceito", c.getAceito());
            item.put("dataAceite", c.getDataAceite());
            item.put("dataRevogacao", c.getDataRevogacao());
            consents.add(item);
        }

        consentimentoService.auditar(usuario.getId(), "ACESSO_AOS_DADOS", "titular consultou os próprios dados");
        return new MeusDadosDTO(usuario.getEmail(), usuario.getPapel(), nome, municipio, codigo, xp,
                competencias, trilhas, curriculo, consents, perfil);
    }

    /** O titular aceita ou recusa as comunicações de marketing (registro com versão e data). */
    @Transactional
    public void registrarEscolhaMarketing(UsuarioAutenticado quem, boolean aceito) {
        consentimentoService.registrar(quem.usuarioId(), Consentimento.FINALIDADE_MARKETING, null, aceito);
    }

    @Transactional
    public void revogar(UsuarioAutenticado quem, String finalidade) {
        consentimentoService.revogar(quem.usuarioId(), finalidade);
    }

    /**
     * Eliminação dos dados pessoais. O talento é anonimizado (nome, e-mail, cidade saem;
     * código anônimo é mantido) e a conta de login é apagada. As entregas continuam
     * existindo para a estatística da plataforma, sem vínculo com uma pessoa.
     */
    @Transactional
    public Map<String, Object> excluirConta(UsuarioAutenticado quem, ExclusaoContaDTO req) {
        if (quem == null || !(quem.isTalento() || quem.isRecrutador())) {
            throw new AcessoNegadoException("A exclusão por código não está disponível para este perfil.");
        }
        Usuario usuario = usuarioRepository.findById(quem.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        if (!passwordEncoder.matches(req.senha(), usuario.getSenhaHash())) {
            throw new IllegalArgumentException("Senha incorreta. A exclusão não foi feita.");
        }
        if (!emailVerificationService.consumirCodigo(
                usuario.getEmail(), usuario.getId(), EmailCodePurpose.ACCOUNT_DELETION, req.codigo())) {
            throw new IllegalArgumentException("Código de e-mail inválido ou expirado. Solicite outro código.");
        }

        Integer talentoId = usuario.getTalentoId();
        if (talentoId != null) {
            talentoRepository.findById(talentoId).ifPresent(t -> {
                String anon = "anonimizado+" + t.getId() + "@verdehubskills.invalid";
                t.setNomeCompleto("Talento anonimizado");
                t.setEmail(anon);
                t.setMunicipio("Não informado");
                talentoRepository.save(t);
            });
        }

        consentimentoService.auditar(usuario.getId(), "EXCLUSAO_CONTA",
                "titular pediu exclusão; dados pessoais anonimizados e acesso encerrado");
        // A conta continua listada para o admin concluir a eliminação definitiva.
        usuario.setAtivo(Boolean.FALSE);
        usuario.setExclusaoSolicitada(Boolean.TRUE);
        usuario.setSenhaHash("");
        usuarioRepository.save(usuario);

        return Map.of(
                "sucesso", true,
                "mensagem", "Seus dados pessoais foram anonimizados e o acesso encerrado. "
                        + "A conta fica registrada para o administrador concluir a eliminação."
        );
    }
}
