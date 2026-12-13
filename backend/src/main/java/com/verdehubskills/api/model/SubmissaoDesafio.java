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

    /** Marca que o XP desta entrega já foi creditado: nunca credita duas vezes. */
    @Column(name = "xp_creditado", nullable = false)
    private Boolean xpCreditado = Boolean.FALSE;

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
    public Boolean getXpCreditado() { return xpCreditado; }
    public void setXpCreditado(Boolean xpCreditado) { this.xpCreditado = xpCreditado; }
    public OffsetDateTime getDataSubmissao() { return dataSubmissao; }
    public void setDataSubmissao(OffsetDateTime dataSubmissao) { this.dataSubmissao = dataSubmissao; }
}
