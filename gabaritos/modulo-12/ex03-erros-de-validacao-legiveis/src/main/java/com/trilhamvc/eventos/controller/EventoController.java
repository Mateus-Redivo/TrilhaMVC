package com.trilhamvc.eventos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.trilhamvc.eventos.exception.RecursoNaoEncontradoException;
import com.trilhamvc.eventos.model.Evento;
import com.trilhamvc.eventos.repository.EventoRepository;

@RestController
@RequestMapping("/eventos")
public class EventoController {

    private final EventoRepository repository;

    public EventoController(EventoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Evento> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Evento buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("evento", id));
    }

    @PostMapping
    public ResponseEntity<Evento> cadastrar(@Valid @RequestBody Evento evento) {
        Evento salvo = repository.save(evento);
        return ResponseEntity.created(URI.create("/eventos/" + salvo.getId())).body(salvo);
    }

    @PutMapping("/{id}")
    public Evento atualizar(@PathVariable Long id, @Valid @RequestBody Evento dados) {
        Evento existente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("evento", id));
        existente.setNome(dados.getNome());
        existente.setLocal(dados.getLocal());
        existente.setDataInicio(dados.getDataInicio());
        existente.setDataFim(dados.getDataFim());
        existente.setVagas(dados.getVagas());
        return repository.save(existente);
    }
}
