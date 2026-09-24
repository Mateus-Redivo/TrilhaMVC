package com.trilhamvc.playlist.model;

public class Musica {

    private Long id;
    private String titulo;
    private String artista;
    private int duracaoSegundos;

    public Musica() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    // A regra do "Desconhecido" mora no Model: é um fato sobre a música
    // ("música sem artista informado tem artista desconhecido"), não sobre a rota.
    // Ela fica no getter, e não no setter, porque o setter nem é chamado
    // quando o JSON chega sem o campo "artista".
    public String getArtista() {
        if (artista == null || artista.isBlank()) {
            return "Desconhecido";
        }
        return artista;
    }
    public void setArtista(String artista) { this.artista = artista; }

    public int getDuracaoSegundos() { return duracaoSegundos; }
    public void setDuracaoSegundos(int duracaoSegundos) { this.duracaoSegundos = duracaoSegundos; }
}
