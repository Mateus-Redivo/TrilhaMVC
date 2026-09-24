package com.trilhamvc.loja.model;

// MODEL: o que é um produto neste sistema. Só dados e o que pertence a eles.
// Repare nos imports: nenhum. O Model não conhece Controller, Repository nem HTTP.
public class Produto {

    private Long id;
    private String nome;
    private double preco;

    public Produto() {
        // Construtor vazio: o Spring usa para transformar o JSON da requisição em objeto
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    // Um getter calculado: aparece no JSON como "precoPix", mas não é guardado em lugar nenhum
    public double getPrecoPix() {
        return preco * 0.9;
    }
}
