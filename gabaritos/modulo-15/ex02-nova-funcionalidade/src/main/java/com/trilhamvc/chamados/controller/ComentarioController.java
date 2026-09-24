package com.trilhamvc.chamados.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.chamados.exception.RecursoNaoEncontradoException;
import com.trilhamvc.chamados.exception.RegraDeNegocioException;
import com.trilhamvc.chamados.model.Chamado;
import com.trilhamvc.chamados.model.Comentario;
import com.trilhamvc.chamados.model.StatusChamado;
import com.trilhamvc.chamados.repository.ChamadoRepository;
import com.trilhamvc.chamados.repository.ComentarioRepository;

// Um Controller próprio, em vez de mais métodos no ChamadoController, que já é o maior do sistema.
// O prefixo é o mesmo (/chamados): as rotas daqui não colidem com as de lá.
@RestController
@RequestMapping("/chamados")
public class ComentarioController {

    private final ComentarioRepository repository;
    private final ChamadoRepository chamadoRepository;

    public ComentarioController(ComentarioRepository repository, ChamadoRepository chamadoRepository) {
        this.repository = repository;
        this.chamadoRepository = chamadoRepository;
    }

    @GetMapping("/{id}/comentarios")
    public List<Comentario> listar(@PathVariable Long id) {
        if (!chamadoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("chamado", id);
        }
        return repository.findByChamadoIdOrderByDataCriacaoAsc(id);
    }

    @GetMapping("/{chamadoId}/comentarios/{comentarioId}")
    public Comentario buscar(@PathVariable Long chamadoId, @PathVariable Long comentarioId) {
        return repository.findByIdAndChamadoId(comentarioId, chamadoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("comentario", comentarioId));
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<Comentario> comentar(@PathVariable Long id, @Valid @RequestBody Comentario comentario) {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("chamado", id));
        // Mais uma regra do ciclo de vida no Controller, como a da transição de status
        if (chamado.getStatus() == StatusChamado.RESOLVIDO) {
            throw new RegraDeNegocioException("chamado resolvido nao recebe comentarios");
        }
        comentario.setChamado(chamado);
        Comentario salvo = repository.save(comentario);
        return ResponseEntity.created(URI.create("/chamados/" + id + "/comentarios/" + salvo.getId())).body(salvo);
    }
}
