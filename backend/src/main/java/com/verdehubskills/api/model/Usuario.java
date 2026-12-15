package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * Credencial de acesso. Uma linha por usuário, ligada ao perfil de domínio
 * (talento ou recrutador) ou solta, no caso do ADMIN. A senha só existe como hash BCrypt.
 * Regra do produto (ADR 0004): o cadastro público cria sempre TALENTO.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    public static final String PAPEL_TALENTO = "TALENTO";
    public static final String PAPEL_RECRUTADOR = "RECRUTADOR";
    public static final String PAPEL_ADMIN = "ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(unique = true, length = 11)
    private String cpf;

    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Column(nullable = false, length = 20)
    private String papel;

    @Column(nullable = false)
    private Boolean ativo = Boolean.TRUE;

    @Column(nullable = false)
    private Boolean pendente = Boolean.FALSE;

    @Column(name = "trocar_senha", nullable = false)
    private Boolean trocarSenha = Boolean.FALSE;

    @Column(name = "talento_id")
    private Integer talentoId;

    @Column(name = "recrutador_id")
    private Integer recrutadorId;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    /** Titular pediu a exclusão (LGPD): a conta fica inativa e listada até o admin concluir. */
    @Column(name = "exclusao_solicitada")
    private Boolean exclusaoSolicitada = Boolean.FALSE;

    public Boolean getExclusaoSolicitada() { return exclusaoSolicitada; }
    public void setExclusaoSolicitada(Boolean exclusaoSolicitada) { this.exclusaoSolicitada = exclusaoSolicitada; }

    public String getPapel() { return papel; }
    public void setPapel(String papel) { this.papel = papel; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public Boolean getPendente() { return pendente; }
    public void setPendente(Boolean pendente) { this.pendente = pendente; }
    public Boolean getTrocarSenha() { return trocarSenha; }
    public void setTrocarSenha(Boolean trocarSenha) { this.trocarSenha = trocarSenha; }
    public Integer getTalentoId() { return talentoId; }
    public void setTalentoId(Integer talentoId) { this.talentoId = talentoId; }
    public Integer getRecrutadorId() { return recrutadorId; }
    public void setRecrutadorId(Integer recrutadorId) { this.recrutadorId = recrutadorId; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
