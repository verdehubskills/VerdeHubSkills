package com.verdehubskills.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "desafios")
public class Desafio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trilha_id")
    private Trilha trilha;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(name = "nivel_dificuldade")
    private Integer nivelDificuldade;

    @Column(name = "xp_recompensa", nullable = false)
    private Integer xpRecompensa;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Trilha getTrilha() { return trilha; }
    public void setTrilha(Trilha trilha) { this.trilha = trilha; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getNivelDificuldade() { return nivelDificuldade; }
    public void setNivelDificuldade(Integer nivelDificuldade) { this.nivelDificuldade = nivelDificuldade; }
    public Integer getXpRecompensa() { return xpRecompensa; }
    public void setXpRecompensa(Integer xpRecompensa) { this.xpRecompensa = xpRecompensa; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
