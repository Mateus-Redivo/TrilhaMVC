package com.trilhamvc.agenda.model;

// MODEL: um horário marcado
public class Horario {

    private String cliente;

    private String dia;

    public Horario() {
    }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getDia() { return dia; }
    public void setDia(String dia) { this.dia = dia; }
}
