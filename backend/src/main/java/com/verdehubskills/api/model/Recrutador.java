package com.verdehubskills.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "recrutadores")
public class Recrutador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Contato do responsável pela vaga (dado pessoal do recrutador)
    @Column(name = "email_contato", length = 150)
    private String emailContato;
    @Column(length = 40)
    private String telefone;
    @Column(length = 20)
    private String cnpj;
    @Column(length = 150)
    private String site;

    @Column(name = "nome_empresa", nullable = false, length = 150)
    private String nomeEmpresa;

    @Column(nullable = false, length = 100)
    private String responsavel;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getEmailContato() { return emailContato; }
    public void setEmailContato(String emailContato) { this.emailContato = emailContato; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public String getSite() { return site; }
    public void setSite(String site) { this.site = site; }
    public String getNomeEmpresa() { return nomeEmpresa; }
    public void setNomeEmpresa(String nomeEmpresa) { this.nomeEmpresa = nomeEmpresa; }
    public String getResponsavel() { return responsavel; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
