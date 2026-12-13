package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/** Trilha de auditoria do tratamento de dados (LGPD, art. 37): quem, o quê, quando. */
@Entity
@Table(name = "auditoria_tratamento")
public class AuditoriaTratamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "usuario_id")
    private Integer usuarioId;

    @Column(nullable = false, length = 40)
    private String acao;

    @Column(length = 255)
    private String detalhe;

    @Column(name = "data_evento")
    private OffsetDateTime dataEvento;

    public AuditoriaTratamento() {}

    public AuditoriaTratamento(Integer usuarioId, String acao, String detalhe) {
        this.usuarioId = usuarioId;
        this.acao = acao;
        this.detalhe = detalhe;
        this.dataEvento = OffsetDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }
    public String getAcao() { return acao; }
    public void setAcao(String acao) { this.acao = acao; }
    public String getDetalhe() { return detalhe; }
    public void setDetalhe(String detalhe) { this.detalhe = detalhe; }
    public OffsetDateTime getDataEvento() { return dataEvento; }
    public void setDataEvento(OffsetDateTime dataEvento) { this.dataEvento = dataEvento; }
}
