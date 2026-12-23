package com.trilhamvc.bicicletas.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Bicicleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    private String modelo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean naOficina;

    public Bicicleta() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public boolean isNaOficina() { return naOficina; }
    public void setNaOficina(boolean naOficina) { this.naOficina = naOficina; }
}
