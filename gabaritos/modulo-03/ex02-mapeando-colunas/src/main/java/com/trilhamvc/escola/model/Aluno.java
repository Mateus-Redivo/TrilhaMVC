package com.trilhamvc.escola.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "alunos")
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // O atributo continua "nome" no Java; só a coluna muda de nome
    @Column(name = "nome_completo", nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 10)
    private String matricula;

    // Sem nullable = false: e-mail é opcional
    @Column(unique = true, length = 150)
    private String email;

    // Sem name: o padrão já transforma anoIngresso em ano_ingresso
    @Column(nullable = false)
    private Integer anoIngresso;

    public Aluno() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAnoIngresso() { return anoIngresso; }
    public void setAnoIngresso(Integer anoIngresso) { this.anoIngresso = anoIngresso; }
}
