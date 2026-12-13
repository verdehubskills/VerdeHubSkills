package com.verdehubskills.api.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

/**
 * Candidatura do talento a uma vaga. É o que liga o talento (que se candidata no site)
 * à triagem do recrutador: uma linha por talento e vaga.
 */
@Entity
@Table(name = "candidaturas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"talento_id", "vaga_id"}))
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "talento_id", nullable = false)
    private Integer talentoId;

    @Column(name = "vaga_id", nullable = false)
    private Integer vagaId;

    @Column(nullable = false, length = 20)
    private String status = "EM_ANALISE";

    @Column(name = "data_candidatura")
    private OffsetDateTime dataCandidatura = OffsetDateTime.now();

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getTalentoId() { return talentoId; }
    public void setTalentoId(Integer talentoId) { this.talentoId = talentoId; }

    public Integer getVagaId() { return vagaId; }
    public void setVagaId(Integer vagaId) { this.vagaId = vagaId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public OffsetDateTime getDataCandidatura() { return dataCandidatura; }
    public void setDataCandidatura(OffsetDateTime dataCandidatura) { this.dataCandidatura = dataCandidatura; }
}
