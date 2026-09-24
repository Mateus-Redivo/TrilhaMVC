package com.trilhamvc.playlist.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.trilhamvc.playlist.exception.RecursoNaoEncontradoException;
import com.trilhamvc.playlist.exception.RegraDeNegocioException;
import com.trilhamvc.playlist.model.Musica;
import com.trilhamvc.playlist.model.Playlist;
import com.trilhamvc.playlist.repository.MusicaRepository;
import com.trilhamvc.playlist.repository.PlaylistRepository;

@RestController
@RequestMapping("/playlists")
public class PlaylistController {

    private final PlaylistRepository repository;
    private final MusicaRepository musicaRepository;

    public PlaylistController(PlaylistRepository repository, MusicaRepository musicaRepository) {
        this.repository = repository;
        this.musicaRepository = musicaRepository;
    }

    @GetMapping
    public List<Playlist> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Playlist buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("playlist", id));
    }

    @PostMapping
    public ResponseEntity<Playlist> cadastrar(@Valid @RequestBody Playlist playlist) {
        Playlist salva = repository.save(playlist);
        return ResponseEntity.created(URI.create("/playlists/" + salva.getId())).body(salva);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("playlist", id);
        }
        if (musicaRepository.existsByPlaylistId(id)) {
            throw new RegraDeNegocioException("playlist possui musicas e nao pode ser removida");
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Sem a checagem, /playlists/99/musicas responderia 200 [], como se a playlist existisse vazia
    @GetMapping("/{id}/musicas")
    public List<Musica> listarMusicas(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("playlist", id);
        }
        return musicaRepository.findByPlaylistId(id);
    }

    // A playlist vem da URL, nunca do corpo
    @PostMapping("/{id}/musicas")
    public ResponseEntity<Musica> adicionarMusica(@PathVariable Long id, @Valid @RequestBody Musica musica) {
        Playlist playlist = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("playlist", id));
        musica.setPlaylist(playlist);
        Musica salva = musicaRepository.save(musica);
        return ResponseEntity.created(URI.create("/playlists/" + id + "/musicas/" + salva.getId())).body(salva);
    }

    @GetMapping("/{playlistId}/musicas/{musicaId}")
    public Musica buscarMusica(@PathVariable Long playlistId, @PathVariable Long musicaId) {
        return musicaRepository.findByIdAndPlaylistId(musicaId, playlistId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("musica", musicaId));
    }

    @DeleteMapping("/{playlistId}/musicas/{musicaId}")
    public ResponseEntity<Void> removerMusica(@PathVariable Long playlistId, @PathVariable Long musicaId) {
        Musica musica = musicaRepository.findByIdAndPlaylistId(musicaId, playlistId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("musica", musicaId));
        musicaRepository.delete(musica);
        return ResponseEntity.noContent().build();
    }
}
