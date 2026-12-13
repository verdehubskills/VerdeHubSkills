package com.verdehubskills.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vagas_competencias")
public class VagaCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vaga_id")
    private Vaga vaga;

    @Column(name = "nome_competencia", nullable = false, length = 100)
    private String nomeCompetencia;

    @Column(name = "peso_exigido", nullable = false)
    private Integer pesoExigido;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Vaga getVaga() { return vaga; }
    public void setVaga(Vaga vaga) { this.vaga = vaga; }
    public String getNomeCompetencia() { return nomeCompetencia; }
    public void setNomeCompetencia(String nomeCompetencia) { this.nomeCompetencia = nomeCompetencia; }
    public Integer getPesoExigido() { return pesoExigido; }
    public void setPesoExigido(Integer pesoExigido) { this.pesoExigido = pesoExigido; }
}
