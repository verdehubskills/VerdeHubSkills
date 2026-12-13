package com.verdehubskills.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "talento_competencias")
public class TalentoCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talento_id")
    private Talento talento;

    @Column(name = "nome_competencia", nullable = false, length = 100)
    private String nomeCompetencia;

    @Column(nullable = false, length = 50)
    private String categoria;

    @Column(nullable = false)
    private Integer proficiencia;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Talento getTalento() { return talento; }
    public void setTalento(Talento talento) { this.talento = talento; }
    public String getNomeCompetencia() { return nomeCompetencia; }
    public void setNomeCompetencia(String nomeCompetencia) { this.nomeCompetencia = nomeCompetencia; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public Integer getProficiencia() { return proficiencia; }
    public void setProficiencia(Integer proficiencia) { this.proficiencia = proficiencia; }
}
