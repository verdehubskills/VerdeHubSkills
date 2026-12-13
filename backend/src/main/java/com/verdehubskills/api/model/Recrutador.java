package com.verdehubskills.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "recrutadores")
public class Recrutador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome_empresa", nullable = false, length = 150)
    private String nomeEmpresa;

    @Column(nullable = false, length = 100)
    private String responsavel;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNomeEmpresa() { return nomeEmpresa; }
    public void setNomeEmpresa(String nomeEmpresa) { this.nomeEmpresa = nomeEmpresa; }
    public String getResponsavel() { return responsavel; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
