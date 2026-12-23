package com.trilhamvc.oficina.model;

// MODEL: peças usadas num conserto
public class Troca {

    private Long id;

    private long pecaId;

    private int quantidade;

    public Troca() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getPecaId() { return pecaId; }
    public void setPecaId(long pecaId) { this.pecaId = pecaId; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
}
