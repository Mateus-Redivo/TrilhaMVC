package com.trilhamvc.loja.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// MODEL: o que é um produto neste sistema.
// Os módulos 03 (entidade), 07 (o que sai no JSON) e 11 (validação) estão todos aqui.
@Entity
public class Produto {

    // READ_ONLY (módulo 08): quem escolhe o id é o banco, nunca o cliente
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "o nome e obrigatorio")
    @Size(max = 100, message = "o nome deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotNull(message = "o preco e obrigatorio")
    @PositiveOrZero(message = "o preco deve ser maior ou igual a zero")
    private Double preco;

    // Dado interno: entra no POST/PUT, nunca sai na resposta (módulo 07)
    @PositiveOrZero(message = "o custo deve ser maior ou igual a zero")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double custo;

    // Sai na resposta, mas o cliente não consegue definir (módulo 07)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime dataCadastro = LocalDateTime.now();

    // NOVO no módulo 13: muitos produtos para uma categoria.
    // Este é o lado DONO do relacionamento: a coluna categoria_id fica na tabela produto.
    @NotNull(message = "a categoria e obrigatoria")
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public Produto() {
        // Construtor vazio: exigido pelo JPA e usado pelo Jackson.
        // Só ele, de propósito: um construtor público com parâmetros (nome, preco) faz o
        // Jackson 3 escrever esses campos antes dos outros, e o JSON sai fora da ordem alfabética.
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public Double getCusto() { return custo; }
    public void setCusto(Double custo) { this.custo = custo; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    // Existe no objeto, mas não aparece na resposta (módulo 07)
    @JsonIgnore
    public Double getMargem() {
        if (preco == null || custo == null) {
            return null;
        }
        return preco - custo;
    }

    // Getter calculado: aparece no JSON como "precoPix" (módulo 01)
    public Double getPrecoPix() {
        if (preco == null) {
            return null;
        }
        return preco * 0.9;
    }
}
