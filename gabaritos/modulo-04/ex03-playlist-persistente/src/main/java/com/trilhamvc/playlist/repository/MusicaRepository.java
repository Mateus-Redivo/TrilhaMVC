package com.trilhamvc.playlist.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.playlist.model.Musica;

// Do MusicaRepository do módulo 01: a lista e o proximoId viraram a tabela e o IDENTITY;
// listarTodas, buscarPorId e salvar viraram findAll, findById e save;
// o trim do título foi para o setTitulo da Musica.
public interface MusicaRepository extends JpaRepository<Musica, Long> {
}
