package com.trilhamvc.loja.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

// MODEL: o que é um produto neste sistema. Também é uma tabela no banco (módulo 03).
// NOVO no módulo 07: as anotações do Jackson decidem o que entra e o que sai no JSON.
// Ou seja, a partir daqui esta classe também decide a própria View.
@Entity
public class Produto {

    // NOVO no módulo 07: READ_ONLY no id. Ele SAI na resposta, mas um "id" mandado
    // no POST é ignorado. Por isso o Controller não precisa mais do setId(null).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // Double (e não double): "preço não informado" (null) é diferente de "preço zero"
    private Double preco;

    // NOVO no módulo 07: preço de custo, um dado interno da loja.
    // WRITE_ONLY: o cliente pode ENVIAR no POST, mas ele nunca SAI na resposta.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double custo;

    // NOVO no módulo 07: quando o produto foi cadastrado.
    // READ_ONLY: SAI na resposta, mas o que o cliente mandar no POST é ignorado.
    // @JsonFormat: em vez de "2026-09-22T18:35:30.123456", sai "22/09/2026 18:35".
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime dataCadastro = LocalDateTime.now();

    public Produto() {
        // Obrigatório: o JPA e o Jackson criam o objeto vazio e depois preenchem os atributos
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public Double getCusto() { return custo; }
    public void setCusto(Double custo) { this.custo = custo; }

    // Sem setter: a data de cadastro é definida uma vez, na criação do objeto
    public LocalDateTime getDataCadastro() { return dataCadastro; }

    // Getter calculado: aparece no JSON como "precoPix", mas não vira coluna no banco
    public Double getPrecoPix() {
        if (preco == null) {
            return null;
        }
        return preco * 0.9;
    }

    // NOVO no módulo 07: quanto a loja ganha em cada venda. Existe no objeto
    // (serve para relatórios internos), mas @JsonIgnore tira ele da resposta.
    @JsonIgnore
    public Double getMargem() {
        if (preco == null || custo == null) {
            return null;
        }
        return preco - custo;
    }
}
