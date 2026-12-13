package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "solicitacoes_entrevista")
public class SolicitacaoEntrevista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vaga_id")
    private Vaga vaga;

    @Column(name = "talento_codigo", nullable = false, length = 50)
    private String talentoCodigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recrutador_id")
    private Recrutador recrutador;

    @Column(length = 30)
    private String status = "AGENDADA";

    @Column(name = "data_solicitacao")
    private OffsetDateTime dataSolicitacao;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Vaga getVaga() { return vaga; }
    public void setVaga(Vaga vaga) { this.vaga = vaga; }
    public String getTalentoCodigo() { return talentoCodigo; }
    public void setTalentoCodigo(String talentoCodigo) { this.talentoCodigo = talentoCodigo; }
    public Recrutador getRecrutador() { return recrutador; }
    public void setRecrutador(Recrutador recrutador) { this.recrutador = recrutador; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public OffsetDateTime getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(OffsetDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }
}
