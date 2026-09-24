package com.trilhamvc.playlist.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.playlist.model.Playlist;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
}
