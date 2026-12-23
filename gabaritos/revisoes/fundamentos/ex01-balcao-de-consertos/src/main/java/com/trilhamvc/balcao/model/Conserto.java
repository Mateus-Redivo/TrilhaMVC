package com.trilhamvc.balcao.model;

// MODEL: um conserto da oficina
public class Conserto {

    private Long id;

    private String cliente;

    private String problema;

    private double valor;

    public Conserto() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getProblema() { return problema; }
    public void setProblema(String problema) { this.problema = problema; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
}
