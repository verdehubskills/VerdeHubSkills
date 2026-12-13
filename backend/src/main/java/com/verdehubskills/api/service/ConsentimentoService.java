package com.verdehubskills.api.service;

import com.verdehubskills.api.model.AuditoriaTratamento;
import com.verdehubskills.api.model.Consentimento;
import com.verdehubskills.api.repository.AuditoriaTratamentoRepository;
import com.verdehubskills.api.repository.ConsentimentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Consentimento e auditoria (LGPD, Lei 13.709/2018).
 * - Todo tratamento começa com base legal registrada: aqui, consentimento com finalidade,
 *   versão do documento, data e IP de origem.
 * - Revogar registra a data e mantém o histórico (art. 8º, §5º).
 * - Cada ação relevante deixa rastro em auditoria_tratamento (art. 37).
 */
@Service
public class ConsentimentoService {

    /** Versão vigente dos Termos de Uso e da Política de Privacidade. */
    public static final String VERSAO_DOCUMENTOS = "1.0";

    private final ConsentimentoRepository consentimentoRepository;
    private final AuditoriaTratamentoRepository auditoriaRepository;

    public ConsentimentoService(ConsentimentoRepository consentimentoRepository,
                                AuditoriaTratamentoRepository auditoriaRepository) {
        this.consentimentoRepository = consentimentoRepository;
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional
    public void registrar(Integer usuarioId, String finalidade, String ip) {
        registrar(usuarioId, finalidade, ip, true);
    }

    /** Registra a escolha do titular: aceito = true ou recusado = false. */
    @Transactional
    public void registrar(Integer usuarioId, String finalidade, String ip, boolean aceito) {
        Consentimento c = new Consentimento();
        c.setUsuarioId(usuarioId);
        c.setFinalidade(finalidade);
        c.setVersaoDocumento(VERSAO_DOCUMENTOS);
        c.setAceito(aceito);
        c.setDataAceite(OffsetDateTime.now());
        c.setIpOrigem(ip);
        consentimentoRepository.save(c);
        auditar(usuarioId, aceito ? "CONSENTIMENTO_REGISTRADO" : "CONSENTIMENTO_RECUSADO", finalidade);
    }

    @Transactional
    public void revogar(Integer usuarioId, String finalidade) {
        List<Consentimento> ativos = consentimentoRepository.findByUsuarioIdAndFinalidade(usuarioId, finalidade);
        OffsetDateTime agora = OffsetDateTime.now();
        for (Consentimento c : ativos) {
            if (Boolean.TRUE.equals(c.getAceito())) {
                c.setAceito(Boolean.FALSE);
                c.setDataRevogacao(agora);
                consentimentoRepository.save(c);
            }
        }
        auditar(usuarioId, "REVOGACAO_CONSENTIMENTO", finalidade);
    }

    @Transactional(readOnly = true)
    public boolean temConsentimentoAtivo(Integer usuarioId, String finalidade) {
        return consentimentoRepository
                .findFirstByUsuarioIdAndFinalidadeAndAceitoTrueOrderByDataAceiteDesc(usuarioId, finalidade)
                .isPresent();
    }

    @Transactional(readOnly = true)
    public List<Consentimento> listar(Integer usuarioId) {
        return consentimentoRepository.findByUsuarioIdOrderByDataAceiteDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public Optional<Consentimento> vigente(Integer usuarioId, String finalidade) {
        return consentimentoRepository
                .findFirstByUsuarioIdAndFinalidadeAndAceitoTrueOrderByDataAceiteDesc(usuarioId, finalidade);
    }

    @Transactional
    public void auditar(Integer usuarioId, String acao, String detalhe) {
        auditoriaRepository.save(new AuditoriaTratamento(usuarioId, acao,
                detalhe == null ? null : detalhe.substring(0, Math.min(255, detalhe.length()))));
    }
}
