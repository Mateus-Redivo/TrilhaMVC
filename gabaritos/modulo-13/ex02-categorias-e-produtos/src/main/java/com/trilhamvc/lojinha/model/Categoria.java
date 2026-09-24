package com.trilhamvc.lojinha.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Categoria {

    // Sem READ_ONLY: o corpo do POST /produtos manda "categoria": {"id": 1}
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "o nome da categoria e obrigatorio")
    @Column(nullable = false)
    private String nome;

    // Sai na resposta, mas cada produto aparece sem a sua categoria (corta o ciclo deste lado).
    // READ_ONLY: uma lista "produtos" no POST /categorias é ignorada.
    @OneToMany(mappedBy = "categoria")
    @JsonIgnoreProperties("categoria")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<Produto> produtos = new ArrayList<>();

    public Categoria() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Produto> getProdutos() { return produtos; }
}
