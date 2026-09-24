package com.trilhamvc.playlist.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "o nome da playlist e obrigatorio")
    @Column(nullable = false)
    private String nome;

    // Aqui a lista SAI no JSON (o enunciado pede a playlist com as músicas).
    // O ciclo é cortado do outro lado: Musica.playlist tem @JsonIgnore.
    // READ_ONLY: músicas entram pela rota /playlists/{id}/musicas, nunca no POST da playlist.
    @OneToMany(mappedBy = "playlist")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<Musica> musicas = new ArrayList<>();

    public Playlist() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Musica> getMusicas() { return musicas; }
}
