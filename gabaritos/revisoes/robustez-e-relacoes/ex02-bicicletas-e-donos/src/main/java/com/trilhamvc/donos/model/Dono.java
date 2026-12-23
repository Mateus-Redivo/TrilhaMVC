package com.trilhamvc.donos.model;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Dono {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "o nome e obrigatorio")
    private String nome;

    @OneToMany(mappedBy = "dono")
    @JsonIgnore
    private List<Bicicleta> bicicletas = new ArrayList<>();

    public Dono() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Bicicleta> getBicicletas() { return bicicletas; }
    public void setBicicletas(List<Bicicleta> bicicletas) { this.bicicletas = bicicletas; }
}
