package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * Trilha concluída por um talento. É o que conta como "trilhas concluídas" no perfil
 * e no desempate do match — nunca um número digitado à mão.
 */
@Entity
@Table(name = "talento_trilhas")
public class TalentoTrilha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "talento_id", nullable = false)
    private Integer talentoId;

    @Column(name = "trilha_id", nullable = false)
    private Integer trilhaId;

    @Column(name = "concluida_em")
    private OffsetDateTime concluidaEm;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getTalentoId() { return talentoId; }
    public void setTalentoId(Integer talentoId) { this.talentoId = talentoId; }
    public Integer getTrilhaId() { return trilhaId; }
    public void setTrilhaId(Integer trilhaId) { this.trilhaId = trilhaId; }
    public OffsetDateTime getConcluidaEm() { return concluidaEm; }
    public void setConcluidaEm(OffsetDateTime concluidaEm) { this.concluidaEm = concluidaEm; }
}
