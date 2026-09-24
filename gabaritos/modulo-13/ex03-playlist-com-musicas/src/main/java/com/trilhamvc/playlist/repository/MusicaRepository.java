package com.trilhamvc.playlist.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.playlist.model.Musica;

public interface MusicaRepository extends JpaRepository<Musica, Long> {

    List<Musica> findByPlaylistId(Long playlistId);

    boolean existsByPlaylistId(Long playlistId);

    // where id = ? and playlist_id = ?: música de outra playlist volta como Optional vazio
    Optional<Musica> findByIdAndPlaylistId(Long id, Long playlistId);
}
