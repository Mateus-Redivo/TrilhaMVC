package com.trilhamvc.loja.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// MODEL: o que é um produto neste sistema.
// NOVO no módulo 03: @Entity diz ao JPA que esta classe vira uma tabela (produto)
// e que cada objeto Produto pode virar uma linha dessa tabela.
@Entity
public class Produto {

    // A chave primária: o número que identifica cada linha.
    // IDENTITY: quem gera o número é o banco (1, 2, 3...), não o Java.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Coluna obrigatória (not null) com no máximo 100 caracteres
    @Column(nullable = false, length = 100)
    private String nome;

    // NOVO no módulo 03: Double (com D maiúsculo) em vez de double.
    // Double aceita null, e "preço não informado" é diferente de "preço zero".
    private Double preco;

    // Construtor vazio: obrigatório para o JPA (que cria o objeto antes de preencher
    // com os dados da linha) e usado pelo Jackson (que cria o objeto antes de preencher
    // com os dados do JSON). Se um dia a classe ganhar um construtor com parâmetros,
    // este precisa continuar escrito: o Java só cria o vazio sozinho quando não há nenhum.
    public Produto() {
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    // Continua sendo um getter calculado. Com Double, o preço pode ser null:
    // sem esta checagem, "null * 0.9" lançaria NullPointerException.
    public Double getPrecoPix() {
        if (preco == null) {
            return null;
        }
        return preco * 0.9;
    }
}
