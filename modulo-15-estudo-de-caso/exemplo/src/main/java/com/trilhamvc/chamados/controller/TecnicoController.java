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
import com.trilhamvc.chamados.model.Tecnico;
import com.trilhamvc.chamados.repository.ChamadoRepository;
import com.trilhamvc.chamados.repository.TecnicoRepository;

// CONTROLLER: as rotas de /tecnicos.
@RestController
@RequestMapping("/tecnicos")
public class TecnicoController {

    private final TecnicoRepository repository;
    private final ChamadoRepository chamadoRepository;

    public TecnicoController(TecnicoRepository repository, ChamadoRepository chamadoRepository) {
        this.repository = repository;
        this.chamadoRepository = chamadoRepository;
    }

    @GetMapping
    public List<Tecnico> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Tecnico buscar(@PathVariable Long id) {
        return tecnicoExistente(id);
    }

    @PostMapping
    public ResponseEntity<Tecnico> cadastrar(@Valid @RequestBody Tecnico tecnico) {
        // O @Valid confere o FORMATO do e-mail. Se ele já está em uso é outra pergunta,
        // que só o banco responde: por isso é regra de negócio (409), não validação (400).
        if (repository.existsByEmailIgnoreCase(tecnico.getEmail())) {
            throw new RegraDeNegocioException("ja existe um tecnico com este email");
        }
        Tecnico salvo = repository.save(tecnico);
        return ResponseEntity.created(URI.create("/tecnicos/" + salvo.getId())).body(salvo);
    }

    // Técnico sem chamados responde 200 com [] (lista vazia não é erro)
    @GetMapping("/{id}/chamados")
    public List<Chamado> listarChamados(@PathVariable Long id) {
        tecnicoExistente(id);
        return chamadoRepository.findByTecnicoId(id);
    }

    private Tecnico tecnicoExistente(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("tecnico", id));
    }
}
