package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "submissoes_desafios")
public class SubmissaoDesafio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talento_id")
    private Talento talento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "desafio_id")
    private Desafio desafio;

    @Column(name = "url_entrega", nullable = false, length = 255)
    private String urlEntrega;

    @Column(length = 30)
    private String status = "PENDENTE";

    @Column(name = "data_submissao")
    private OffsetDateTime dataSubmissao;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Talento getTalento() { return talento; }
    public void setTalento(Talento talento) { this.talento = talento; }
    public Desafio getDesafio() { return desafio; }
    public void setDesafio(Desafio desafio) { this.desafio = desafio; }
    public String getUrlEntrega() { return urlEntrega; }
    public void setUrlEntrega(String urlEntrega) { this.urlEntrega = urlEntrega; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public OffsetDateTime getDataSubmissao() { return dataSubmissao; }
    public void setDataSubmissao(OffsetDateTime dataSubmissao) { this.dataSubmissao = dataSubmissao; }
}
