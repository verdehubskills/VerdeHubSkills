package com.verdehubskills.api.service;

import com.verdehubskills.api.dto.*;
import com.verdehubskills.api.exception.AcessoNegadoException;
import com.verdehubskills.api.exception.CredenciaisInvalidasException;
import com.verdehubskills.api.exception.ResourceNotFoundException;
import com.verdehubskills.api.model.Consentimento;
import com.verdehubskills.api.model.Recrutador;
import com.verdehubskills.api.model.Talento;
import com.verdehubskills.api.model.Usuario;
import com.verdehubskills.api.repository.RecrutadorRepository;
import com.verdehubskills.api.repository.SubmissaoDesafioRepository;
import com.verdehubskills.api.repository.TalentoCompetenciaRepository;
import com.verdehubskills.api.repository.TalentoTrilhaRepository;
import com.verdehubskills.api.repository.TalentoRepository;
import com.verdehubskills.api.repository.UsuarioRepository;
import com.verdehubskills.api.security.JwtAuthenticationFilter.UsuarioAutenticado;
import com.verdehubskills.api.security.TokenService;
import com.verdehubskills.api.util.CnpjUtils;
import com.verdehubskills.api.util.CpfUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Identidade e acesso (ADR 0004).
 * Regras que este serviço garante:
 *  - cadastro público cria SEMPRE TALENTO, ignorando qualquer papel que o cliente mande;
 *  - recrutador só nasce por ação do ADMIN, com senha temporária e troca obrigatória;
 *  - conta inativa não autentica;
 *  - quem altera conta de outro é só o ADMIN.
 */
@Service
public class AuthService {

    private static final String ALFABETO_SENHA = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final TalentoRepository talentoRepository;
    private final RecrutadorRepository recrutadorRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final EmailVerificationService emailVerificationService;
    private final ConsentimentoService consentimentoService;
    private final TalentoTrilhaRepository talentoTrilhaRepository;
    private final TalentoCompetenciaRepository talentoCompetenciaRepository;
    private final SubmissaoDesafioRepository submissaoDesafioRepository;
    private final com.verdehubskills.api.repository.CandidaturaRepository candidaturaRepository;

    public AuthService(UsuarioRepository usuarioRepository,
                       TalentoRepository talentoRepository,
                       RecrutadorRepository recrutadorRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService,
                       EmailVerificationService emailVerificationService,
                       ConsentimentoService consentimentoService,
                       TalentoTrilhaRepository talentoTrilhaRepository,
                       TalentoCompetenciaRepository talentoCompetenciaRepository,
                       SubmissaoDesafioRepository submissaoDesafioRepository,
                       com.verdehubskills.api.repository.CandidaturaRepository candidaturaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.talentoRepository = talentoRepository;
        this.recrutadorRepository = recrutadorRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.emailVerificationService = emailVerificationService;
        this.consentimentoService = consentimentoService;
        this.talentoTrilhaRepository = talentoTrilhaRepository;
        this.talentoCompetenciaRepository = talentoCompetenciaRepository;
        this.submissaoDesafioRepository = submissaoDesafioRepository;
        this.candidaturaRepository = candidaturaRepository;
    }

    // ---------------------------------------------------------------- login

    @Transactional
    public LoginResponseDTO login(LoginRequestDTO req) {
        String identificador = req.identificador().trim();
        Usuario usuario = identificador.contains("@")
                ? usuarioRepository.buscarPorEmail(identificador)
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail, CPF ou senha inválidos."))
                : encontrarPorCpf(identificador);
        if (usuario == null) {
            throw new CredenciaisInvalidasException("E-mail, CPF ou senha inválidos.");
        }

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new CredenciaisInvalidasException("Conta desativada. Fale com o administrador da plataforma.");
        }
        if (!passwordEncoder.matches(req.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException("E-mail, CPF ou senha inválidos.");
        }
        consentimentoService.auditar(usuario.getId(), "LOGIN", "acesso autenticado");
        return montarResposta(usuario);
    }

    private Usuario encontrarPorCpf(String identificador) {
        String cpf = CpfUtils.normalizar(identificador);
        if (cpf == null) return null;
        return usuarioRepository.findByCpf(cpf).orElse(null);
    }

    // ------------------------------------------------------------- cadastro

    public void solicitarCodigoCadastro(String email) {
        emailVerificationService.enviarCodigo(normalizar(email), null, EmailCodePurpose.REGISTRATION);
    }

    public void solicitarCodigoTrocaSenha(UsuarioAutenticado quem) {
        Usuario usuario = usuarioParaCodigo(quem);
        emailVerificationService.enviarCodigo(usuario.getEmail(), usuario.getId(), EmailCodePurpose.PASSWORD_CHANGE);
    }

    public void solicitarCodigoExclusaoConta(UsuarioAutenticado quem) {
        Usuario usuario = usuarioParaCodigo(quem);
        emailVerificationService.enviarCodigo(usuario.getEmail(), usuario.getId(), EmailCodePurpose.ACCOUNT_DELETION);
    }

    /**
     * Cadastro público: talento entra na hora. O corpo não tem campo de papel; se o cliente
     * mandar "role"/"papel" no JSON, é simplesmente ignorado pelo mapeamento.
     */
    @Transactional
    public LoginResponseDTO cadastrarTalento(CadastroTalentoRequestDTO req) {
        String email = normalizar(req.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException("Este e-mail já está cadastrado. Faça login.");
        }
        String cpf = CpfUtils.normalizar(req.cpf());
        if (cpf == null) {
            throw new IllegalArgumentException("Informe um CPF válido com 11 dígitos verificadores corretos.");
        }
        if (usuarioRepository.existsByCpf(cpf)) {
            throw new IllegalStateException("Este CPF já está cadastrado. Faça login.");
        }
        if (!emailVerificationService.consumirCodigo(email, null, EmailCodePurpose.REGISTRATION, req.codigoEmail())) {
            throw new IllegalArgumentException("Código de e-mail inválido ou expirado. Solicite outro código.");
        }

        Talento talento = new Talento();
        talento.setNomeCompleto(req.nome().trim());
        talento.setEmail(email);
        talento.setMunicipio(req.municipio().trim());
        talento.setNivelXp(0);
        talento.setCodigoAnonimo("PENDENTE");
        talento = talentoRepository.save(talento);
        // O código anônimo é o que aparece na triagem às cegas; deriva do id, nunca do nome.
        talento.setCodigoAnonimo(String.format("TALENTO-#%03d", talento.getId()));
        talento = talentoRepository.save(talento);

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setCpf(cpf);
        usuario.setSenhaHash(passwordEncoder.encode(req.senha()));
        usuario.setPapel(Usuario.PAPEL_TALENTO);
        usuario.setAtivo(Boolean.TRUE);
        usuario.setPendente(Boolean.FALSE);
        usuario.setTrocarSenha(Boolean.FALSE);
        usuario.setTalentoId(talento.getId());
        usuario = usuarioRepository.save(usuario);

        // LGPD: o consentimento é registrado ANTES de a conta valer, com versão do documento.
        consentimentoService.registrar(usuario.getId(), Consentimento.FINALIDADE_TERMOS, null);
        // A escolha de novidades é registrada sempre: aceitou ou recusou (vontade explícita).
        consentimentoService.registrar(usuario.getId(), Consentimento.FINALIDADE_MARKETING, null,
                Boolean.TRUE.equals(req.aceiteMarketing()));
        consentimentoService.auditar(usuario.getId(), "CADASTRO",
                "conta de talento criada; consentimento versão " + ConsentimentoService.VERSAO_DOCUMENTOS);

        return montarResposta(usuario);
    }

    // ------------------------------------------------------------- admin

    /** Só ADMIN: cria a conta de recrutador com senha temporária e troca obrigatória. */
    @Transactional
    public RecrutadorCriadoResponseDTO criarRecrutador(UsuarioAutenticado quem, CriarRecrutadorRequestDTO req) {
        exigirAdmin(quem);
        String email = normalizar(req.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }

        Recrutador recrutador = new Recrutador();
        recrutador.setNomeEmpresa(req.nomeEmpresa().trim());
        recrutador.setResponsavel(req.responsavel().trim());
        recrutador.setEmail(email);
        // Contato da empresa: sem ele o talento não tem como falar com quem publica a vaga.
        recrutador.setEmailContato(limpar(req.emailContato()) != null ? limpar(req.emailContato()) : email);
        recrutador.setTelefone(limpar(req.telefone()));
        recrutador.setCnpj(CnpjUtils.formatar(req.cnpj()));
        recrutador.setSite(limpar(req.site()));
        recrutador = recrutadorRepository.save(recrutador);

        String senhaTemporaria = gerarSenhaTemporaria();
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setSenhaHash(passwordEncoder.encode(senhaTemporaria));
        usuario.setPapel(Usuario.PAPEL_RECRUTADOR);
        usuario.setAtivo(Boolean.TRUE);
        usuario.setPendente(Boolean.FALSE);
        usuario.setTrocarSenha(Boolean.TRUE);
        usuario.setRecrutadorId(recrutador.getId());
        usuario = usuarioRepository.save(usuario);

        return new RecrutadorCriadoResponseDTO(
                usuario.getId(), recrutador.getId(), email, senhaTemporaria, true,
                "Recrutador criado. Entregue a senha temporária por canal privado; ele será obrigado a trocá-la no primeiro acesso.",
                recrutador.getNomeEmpresa(), recrutador.getResponsavel(), recrutador.getEmailContato(),
                recrutador.getTelefone(), recrutador.getCnpj(), recrutador.getSite());
    }

    @Transactional(readOnly = true)
    public List<UsuarioAdminDTO> listarUsuarios(UsuarioAutenticado quem) {
        exigirAdmin(quem);
        return usuarioRepository.findAll().stream()
                .sorted(Comparator.comparing(Usuario::getPapel).thenComparing(Usuario::getEmail))
                .map(this::paraAdminDTO)
                .toList();
    }

    /** Só ADMIN: ativa ou desativa qualquer conta. */
    @Transactional
    public UsuarioAdminDTO definirAtivo(UsuarioAutenticado quem, Integer usuarioId, boolean ativo) {
        exigirAdmin(quem);
        Usuario alvo = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));
        if (alvo.getId().equals(quem.usuarioId()) && !ativo) {
            throw new IllegalArgumentException("Você não pode desativar a própria conta.");
        }
        alvo.setAtivo(ativo);
        return paraAdminDTO(usuarioRepository.save(alvo));
    }

    /**
     * O titular pediu a exclusão: os dados pessoais já foram anonimizados e o acesso é encerrado,
     * mas a conta continua listada para o admin concluir a eliminação definitiva.
     */
    @Transactional
    public void registrarPedidoDeExclusao(Integer usuarioId) {
        usuarioRepository.findById(usuarioId).ifPresent(u -> {
            u.setAtivo(Boolean.FALSE);
            u.setExclusaoSolicitada(Boolean.TRUE);
            u.setSenhaHash("");
            usuarioRepository.save(u);
        });
    }

    /** Admin conclui a eliminação: a conta sai da plataforma de vez. */
    @Transactional
    public void eliminarDefinitivamente(UsuarioAutenticado quem, Integer usuarioId) {
        exigirAdmin(quem);
        Usuario alvo = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));
        if (Usuario.PAPEL_ADMIN.equals(alvo.getPapel())) {
            throw new AcessoNegadoException("A conta de administrador não pode ser eliminada.");
        }
        if (!Boolean.TRUE.equals(alvo.getExclusaoSolicitada())) {
            throw new IllegalArgumentException("O titular ainda não pediu a exclusão desta conta.");
        }
        Integer talentoId = alvo.getTalentoId();
        usuarioRepository.delete(alvo);
        if (talentoId != null) {
            // Eliminação definitiva: saem também as trilhas, competências e entregas do talento.
            candidaturaRepository.deleteByTalentoId(talentoId);
            talentoTrilhaRepository.deleteByTalentoId(talentoId);
            talentoCompetenciaRepository.deleteByTalentoId(talentoId);
            submissaoDesafioRepository.findByTalentoId(talentoId)
                    .forEach(submissaoDesafioRepository::delete);
            talentoRepository.deleteById(talentoId);
        }
    }

    // ------------------------------------------------------ troca de senha

    @Transactional
    public LoginResponseDTO trocarSenha(UsuarioAutenticado quem, TrocarSenhaRequestDTO req) {
        Usuario usuario = usuarioParaCodigo(quem);
        if (!passwordEncoder.matches(req.senhaAtual(), usuario.getSenhaHash())) {
            throw new IllegalArgumentException("Senha atual incorreta.");
        }
        if (passwordEncoder.matches(req.novaSenha(), usuario.getSenhaHash())) {
            throw new IllegalArgumentException("A nova senha precisa ser diferente da atual.");
        }
        if (!emailVerificationService.consumirCodigo(
                usuario.getEmail(), usuario.getId(), EmailCodePurpose.PASSWORD_CHANGE, req.codigo())) {
            throw new IllegalArgumentException("Código de e-mail inválido ou expirado. Solicite outro código.");
        }
        usuario.setSenhaHash(passwordEncoder.encode(req.novaSenha()));
        usuario.setTrocarSenha(Boolean.FALSE);
        usuario = usuarioRepository.save(usuario);
        return montarResposta(usuario);
    }

    // ------------------------------------------------------------ apoio

    /** Regra de dono: recrutador só mexe em vaga da própria empresa; admin mexe em tudo. */
    public void exigirDonoDaVaga(UsuarioAutenticado quem, Integer vagaRecrutadorId) {
        if (quem == null) {
            throw new AcessoNegadoException("Autenticação necessária.");
        }
        if (quem.isAdmin()) return;
        if (!quem.isRecrutador()) {
            throw new AcessoNegadoException("Apenas o recrutador responsável pela vaga pode fazer esta ação.");
        }
        if (quem.recrutadorId() == null || !quem.recrutadorId().equals(vagaRecrutadorId)) {
            throw new AcessoNegadoException("Esta vaga pertence a outro recrutador.");
        }
    }

    private void exigirAdmin(UsuarioAutenticado quem) {
        if (quem == null || !quem.isAdmin()) {
            throw new AcessoNegadoException("Apenas o administrador da plataforma pode fazer esta ação.");
        }
    }

    private Usuario usuarioParaCodigo(UsuarioAutenticado quem) {
        if (quem == null || quem.isAdmin()
                || !(quem.isTalento() || quem.isRecrutador())) {
            throw new AcessoNegadoException("Esta verificação está disponível apenas para talentos e recrutadores.");
        }
        return usuarioRepository.findById(quem.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
    }

    private LoginResponseDTO montarResposta(Usuario usuario) {
        String nomeExibicao = nomeExibicao(usuario);
        String token = tokenService.gerar(usuario);
        // Dados do próprio perfil para o painel: nunca os de outro talento.
        String nome = null;
        String municipio = null;
        String codigo = null;
        if (usuario.getTalentoId() != null) {
            var talento = talentoRepository.findById(usuario.getTalentoId()).orElse(null);
            if (talento != null) {
                nome = talento.getNomeCompleto();
                municipio = talento.getMunicipio();
                codigo = talento.getCodigoAnonimo();
            }
        }
        return LoginResponseDTO.of(
                token,
                tokenService.getExpiracaoMinutos(),
                usuario.getId(),
                usuario.getEmail(),
                usuario.getPapel(),
                usuario.getTalentoId(),
                usuario.getRecrutadorId(),
                nomeExibicao,
                Boolean.TRUE.equals(usuario.getTrocarSenha()),
                nome,
                municipio,
                codigo
        );
    }

    /** O admin enxerga se o titular aceitou receber novidades por e-mail (LGPD: finalidade MARKETING). */
    private String novidades(Usuario u) {
        try {
            return consentimentoService.vigente(u.getId(), Consentimento.FINALIDADE_MARKETING)
                    .map(c -> Boolean.TRUE.equals(c.getAceito()) ? "ACEITO" : "RECUSADO")
                    .orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    private String nomeExibicao(Usuario usuario) {
        if (usuario.getTalentoId() != null) {
            return talentoRepository.findById(usuario.getTalentoId())
                    .map(Talento::getCodigoAnonimo).orElse("Talento");
        }
        if (usuario.getRecrutadorId() != null) {
            return recrutadorRepository.findById(usuario.getRecrutadorId())
                    .map(Recrutador::getNomeEmpresa).orElse("Recrutador");
        }
        return "Administrador";
    }

    private UsuarioAdminDTO paraAdminDTO(Usuario u) {
        String empresa = u.getRecrutadorId() == null ? null
                : recrutadorRepository.findById(u.getRecrutadorId()).map(Recrutador::getNomeEmpresa).orElse(null);
        Recrutador rec = u.getRecrutadorId() == null ? null
                : recrutadorRepository.findById(u.getRecrutadorId()).orElse(null);
        return new UsuarioAdminDTO(u.getId(), u.getEmail(), u.getPapel(),
                Boolean.TRUE.equals(u.getAtivo()), Boolean.TRUE.equals(u.getPendente()),
                Boolean.TRUE.equals(u.getTrocarSenha()), nomeExibicao(u),
                u.getTalentoId(), u.getRecrutadorId(), empresa,
                rec == null ? null : rec.getResponsavel(),
                rec == null ? null : rec.getEmailContato(),
                rec == null ? null : rec.getTelefone(),
                Boolean.TRUE.equals(u.getExclusaoSolicitada()),
                novidades(u));
    }

    private static String limpar(String valor) {
        if (valor == null) return null;
        String v = valor.trim();
        return v.isEmpty() ? null : v;
    }

    private static String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String gerarSenhaTemporaria() {
        StringBuilder sb = new StringBuilder(12);
        for (int i = 0; i < 12; i++) {
            sb.append(ALFABETO_SENHA.charAt(RANDOM.nextInt(ALFABETO_SENHA.length())));
        }
        return sb.toString();
    }
}
