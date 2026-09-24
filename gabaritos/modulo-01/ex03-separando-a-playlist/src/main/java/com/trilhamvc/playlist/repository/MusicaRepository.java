package com.trilhamvc.playlist.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.trilhamvc.playlist.model.Musica;

@Repository
public class MusicaRepository {

    private final List<Musica> musicas = new ArrayList<>();
    private long proximoId = 1;

    public List<Musica> listarTodas() {
        return musicas;
    }

    public Musica buscarPorId(long id) {
        for (Musica m : musicas) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    public Musica salvar(Musica musica) {
        musica.setTitulo(musica.getTitulo().trim());
        musica.setId(proximoId++);
        musicas.add(musica);
        return musica;
    }
}
