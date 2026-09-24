package com.trilhamvc.chamados.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonIgnore;

// MODEL: um setor da escola que abre chamados (Secretaria, Biblioteca...).
@Entity
public class Setor {

    // Diferente de Chamado e Tecnico, este id NÃO é READ_ONLY. Motivo: o POST de chamado
    // manda "setor": { "id": 2 }, e o Jackson precisa conseguir LER esse id. Se ele fosse
    // READ_ONLY, o setor chegaria sem id. O preço: o POST /setores apaga o id na mão.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "o nome e obrigatorio")
    @Size(max = 60, message = "o nome deve ter no maximo 60 caracteres")
    @Column(nullable = false, length = 60)
    private String nome;

    // O espelho do @ManyToOne que está em Chamado (módulo 13). A coluna setor_id
    // mora na tabela CHAMADO; esta lista só lê o que já está lá.
    // @JsonIgnore corta o JSON infinito: Chamado -> Setor -> chamados -> Chamado...
    @OneToMany(mappedBy = "setor")
    @JsonIgnore
    private List<Chamado> chamados = new ArrayList<>();

    public Setor() {
        // Construtor vazio: exigido pelo JPA e usado pelo Jackson
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Chamado> getChamados() { return chamados; }
    public void setChamados(List<Chamado> chamados) { this.chamados = chamados; }
}
