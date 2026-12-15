package com.verdehubskills.api.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "talentos")
public class Talento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "codigo_anonimo", nullable = false, unique = true, length = 50)
    private String codigoAnonimo;

    @Column(name = "nome_completo", nullable = false, length = 150)
    private String nomeCompleto;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String municipio;

    @Column(name = "nivel_xp")
    private Integer nivelXp = 0;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(length = 150)
    private String tituloProfissional;

    @Column(length = 2000)
    private String resumo;

    @Column(length = 2000)
    private String experiencias;

    @Column(length = 2000)
    private String formacao;

    @Column(length = 9)
    private String cep;

    @Column(length = 120)
    private String logradouro;

    @Column(length = 20)
    private String numero;

    @Column(length = 120)
    private String complemento;

    @Column(length = 80)
    private String bairro;

    @Column(length = 2)
    private String estado;

    @Column(length = 40)
    private String telefone;

    @Column(name = "data_nascimento", length = 10)
    private String dataNascimento;

    @Column(length = 20)
    private String genero;

    @Column(length = 60)
    private String disponibilidade;

    @Column(name = "area_profissional", length = 80)
    private String areaProfissional;

    /** Foto em Base64 ou URL longa: no banco é TEXT. */
    @Column(name = "foto_url", columnDefinition = "TEXT")
    private String fotoUrl;

    @Column(name = "status_moderacao", length = 20)
    private String statusModeracao;

    @Column(name = "motivo_moderacao", length = 255)
    private String motivoModeracao;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCodigoAnonimo() { return codigoAnonimo; }
    public void setCodigoAnonimo(String codigoAnonimo) { this.codigoAnonimo = codigoAnonimo; }
    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTituloProfissional() { return tituloProfissional; }
    public void setTituloProfissional(String tituloProfissional) { this.tituloProfissional = tituloProfissional; }
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public String getExperiencias() { return experiencias; }
    public void setExperiencias(String experiencias) { this.experiencias = experiencias; }
    public String getFormacao() { return formacao; }
    public void setFormacao(String formacao) { this.formacao = formacao; }
    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }
    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(String dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getDisponibilidade() { return disponibilidade; }
    public void setDisponibilidade(String disponibilidade) { this.disponibilidade = disponibilidade; }
    public String getAreaProfissional() { return areaProfissional; }
    public void setAreaProfissional(String areaProfissional) { this.areaProfissional = areaProfissional; }
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    public String getStatusModeracao() { return statusModeracao; }
    public void setStatusModeracao(String statusModeracao) { this.statusModeracao = statusModeracao; }
    public String getMotivoModeracao() { return motivoModeracao; }
    public void setMotivoModeracao(String motivoModeracao) { this.motivoModeracao = motivoModeracao; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }
    public Integer getNivelXp() { return nivelXp; }
    public void setNivelXp(Integer nivelXp) { this.nivelXp = nivelXp; }
    @PrePersist
    void aoCriar() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (statusModeracao == null) statusModeracao = "PENDENTE";
        if (nivelXp == null) nivelXp = 0;
    }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
