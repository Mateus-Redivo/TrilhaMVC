package com.trilhamvc.oficina.model;

// MODEL: uma peça do estoque
public class Peca {

    private Long id;

    private String nome;

    private int estoque;

    public Peca() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }
}
