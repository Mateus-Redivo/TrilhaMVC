package com.trilhamvc.chamados.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.chamados.exception.RecursoNaoEncontradoException;
import com.trilhamvc.chamados.exception.RegraDeNegocioException;
import com.trilhamvc.chamados.model.Chamado;
import com.trilhamvc.chamados.model.Setor;
import com.trilhamvc.chamados.repository.ChamadoRepository;
import com.trilhamvc.chamados.repository.SetorRepository;

// CONTROLLER: as rotas de /setores. Recebe, pede aos Repositories e responde.
// Precisa de DOIS repositories: o de setores e o de chamados (para a rota aninhada
// e para saber se o setor pode ser apagado). O Spring entrega os dois no construtor.
@RestController
@RequestMapping("/setores")
public class SetorController {

    private final SetorRepository repository;
    private final ChamadoRepository chamadoRepository;

    public SetorController(SetorRepository repository, ChamadoRepository chamadoRepository) {
        this.repository = repository;
        this.chamadoRepository = chamadoRepository;
    }

    @GetMapping
    public List<Setor> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Setor buscar(@PathVariable Long id) {
        return setorExistente(id);
    }

    @PostMapping
    public ResponseEntity<Setor> cadastrar(@Valid @RequestBody Setor setor) {
        // O id de Setor não é READ_ONLY (veja o comentário em Setor.java). Então, se o corpo
        // trouxer "id": 1 e ninguém apagar, o save ATUALIZA o setor 1 em vez de criar um novo.
        setor.setId(null);
        Setor salvo = repository.save(setor);
        return ResponseEntity.created(URI.create("/setores/" + salvo.getId())).body(salvo);
    }

    @PutMapping("/{id}")
    public Setor atualizar(@PathVariable Long id, @Valid @RequestBody Setor dados) {
        // Vale sempre o id da URL: buscamos o existente e copiamos os campos do corpo
        Setor existente = setorExistente(id);
        existente.setNome(dados.getNome());
        return repository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        setorExistente(id);
        // Sem esta checagem, o banco recusaria o DELETE (chave estrangeira em chamado.setor_id)
        // e o cliente receberia 500. Com ela, recebe 409 e uma frase que explica o motivo.
        if (chamadoRepository.existsBySetorId(id)) {
            throw new RegraDeNegocioException("o setor " + id + " possui chamados e nao pode ser removido");
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Rota aninhada (módulo 13): os chamados DESTE setor.
    // Setor inexistente é 404; setor sem chamados é 200 com lista vazia (módulo 08).
    @GetMapping("/{id}/chamados")
    public List<Chamado> listarChamados(@PathVariable Long id) {
        setorExistente(id);
        return chamadoRepository.findBySetorId(id);
    }

    // Devolve o setor ou lança a exceção que vira 404 no GlobalExceptionHandler
    private Setor setorExistente(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("setor", id));
    }
}
