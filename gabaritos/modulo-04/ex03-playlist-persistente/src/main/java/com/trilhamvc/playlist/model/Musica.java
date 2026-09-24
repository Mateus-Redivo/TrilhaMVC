package com.trilhamvc.playlist.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Musica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 100)
    private String artista;

    @Column(nullable = false)
    private Integer duracaoSegundos;

    public Musica() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }

    // A regra do título sem espaços mudou-se para cá. No módulo 01 ela estava no salvar()
    // do Repository, mas agora o Repository é uma interface sem código nosso.
    // Aqui ela vale para qualquer caminho que preencha o título (o JSON do POST passa por este
    // setter). No Controller também funcionaria, mas cada rota nova que gravasse músicas
    // teria que lembrar de repetir o trim.
    public void setTitulo(String titulo) {
        if (titulo == null) {
            this.titulo = null;
        } else {
            this.titulo = titulo.trim();
        }
    }

    // Mesma regra do módulo 01: fica no getter, então o banco guarda NULL
    // e só a resposta mostra "Desconhecido".
    public String getArtista() {
        if (artista == null || artista.isBlank()) {
            return "Desconhecido";
        }
        return artista;
    }
    public void setArtista(String artista) { this.artista = artista; }

    public Integer getDuracaoSegundos() { return duracaoSegundos; }
    public void setDuracaoSegundos(Integer duracaoSegundos) { this.duracaoSegundos = duracaoSegundos; }
}
