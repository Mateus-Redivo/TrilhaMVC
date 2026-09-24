package com.trilhamvc.loja.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// MODEL: uma categoria agrupa vários produtos (Informatica, Escritorio...).
// NOVO no módulo 13: a entidade inteira é nova.
@Entity
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "o nome da categoria e obrigatorio")
    @Size(max = 50, message = "o nome da categoria deve ter no maximo 50 caracteres")
    @Column(nullable = false, length = 50)
    private String nome;

    // O lado "espelho" do relacionamento. mappedBy = "categoria" quer dizer:
    // "quem manda nesta ligação é o atributo categoria da classe Produto".
    // Esta lista NÃO cria coluna nenhuma na tabela categoria.
    //
    // @JsonIgnore corta o JSON infinito: sem ele, Produto -> categoria -> produtos
    // -> Produto -> categoria -> ... nunca termina (veja o README, seção 3).
    @OneToMany(mappedBy = "categoria")
    @JsonIgnore
    private List<Produto> produtos = new ArrayList<>();

    public Categoria() {
        // Construtor vazio: exigido pelo JPA e usado pelo Jackson
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Produto> getProdutos() { return produtos; }
}
