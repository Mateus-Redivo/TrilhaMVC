package com.trilhamvc.loja.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// MODEL: o que é um produto neste sistema. Desde o módulo 03, também é uma tabela no banco.
// Neste módulo nada mudou aqui: o assunto é o Controller.
@Entity
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // Double (e não double): "preço não informado" (null) é diferente de "preço zero"
    private Double preco;

    public Produto() {
        // Obrigatório: o JPA e o Jackson criam o objeto vazio e depois preenchem os atributos
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    // Getter calculado: aparece no JSON como "precoPix", mas não vira coluna no banco
    public Double getPrecoPix() {
        if (preco == null) {
            return null;
        }
        return preco * 0.9;
    }
}
