package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "vagas")
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recrutador_id")
    private Recrutador recrutador;

    @Column(name = "titulo_cargo", nullable = false, length = 150)
    private String tituloCargo;

    @Column(nullable = false, length = 100)
    private String municipio;

    @Column(nullable = false, length = 50)
    private String modalidade;

    @Column(length = 30)
    private String status = "ATIVA";

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "faixa_salarial", length = 100)
    private String faixaSalarial;

    @Column(name = "tipo_contrato", length = 100)
    private String tipoContrato;

    @Column(length = 100)
    private String jornada;

    @Column(columnDefinition = "TEXT")
    private String beneficios;

    @Column(name = "prazo_candidatura")
    private LocalDate prazoCandidatura;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Recrutador getRecrutador() { return recrutador; }
    public void setRecrutador(Recrutador recrutador) { this.recrutador = recrutador; }
    public String getTituloCargo() { return tituloCargo; }
    public void setTituloCargo(String tituloCargo) { this.tituloCargo = tituloCargo; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }
    public String getModalidade() { return modalidade; }
    public void setModalidade(String modalidade) { this.modalidade = modalidade; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getFaixaSalarial() { return faixaSalarial; }
    public void setFaixaSalarial(String faixaSalarial) { this.faixaSalarial = faixaSalarial; }
    public String getTipoContrato() { return tipoContrato; }
    public void setTipoContrato(String tipoContrato) { this.tipoContrato = tipoContrato; }
    public String getJornada() { return jornada; }
    public void setJornada(String jornada) { this.jornada = jornada; }
    public String getBeneficios() { return beneficios; }
    public void setBeneficios(String beneficios) { this.beneficios = beneficios; }
    public LocalDate getPrazoCandidatura() { return prazoCandidatura; }
    public void setPrazoCandidatura(LocalDate prazoCandidatura) { this.prazoCandidatura = prazoCandidatura; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
