package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * Consentimento do titular (LGPD, art. 8º). Guarda a finalidade, a versão do documento
 * aceita, quando foi aceito e quando foi revogado. Revogar não apaga o histórico:
 * registra a data, porque o próprio registro é prova de conformidade.
 */
@Entity
@Table(name = "consentimentos")
public class Consentimento {

    public static final String FINALIDADE_TERMOS = "TERMOS_E_PRIVACIDADE";
    public static final String FINALIDADE_MARKETING = "MARKETING";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "usuario_id", nullable = false)
    private Integer usuarioId;

    @Column(nullable = false, length = 60)
    private String finalidade;

    @Column(name = "versao_documento", nullable = false, length = 20)
    private String versaoDocumento;

    @Column(nullable = false)
    private Boolean aceito = Boolean.TRUE;

    @Column(name = "data_aceite")
    private OffsetDateTime dataAceite;

    @Column(name = "data_revogacao")
    private OffsetDateTime dataRevogacao;

    @Column(name = "ip_origem", length = 45)
    private String ipOrigem;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }
    public String getFinalidade() { return finalidade; }
    public void setFinalidade(String finalidade) { this.finalidade = finalidade; }
    public String getVersaoDocumento() { return versaoDocumento; }
    public void setVersaoDocumento(String versaoDocumento) { this.versaoDocumento = versaoDocumento; }
    public Boolean getAceito() { return aceito; }
    public void setAceito(Boolean aceito) { this.aceito = aceito; }
    public OffsetDateTime getDataAceite() { return dataAceite; }
    public void setDataAceite(OffsetDateTime dataAceite) { this.dataAceite = dataAceite; }
    public OffsetDateTime getDataRevogacao() { return dataRevogacao; }
    public void setDataRevogacao(OffsetDateTime dataRevogacao) { this.dataRevogacao = dataRevogacao; }
    public String getIpOrigem() { return ipOrigem; }
    public void setIpOrigem(String ipOrigem) { this.ipOrigem = ipOrigem; }
}
