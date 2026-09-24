package com.trilhamvc.filmes.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.trilhamvc.filmes.exception.CampoInvalidoException;
import com.trilhamvc.filmes.exception.RecursoNaoEncontradoException;
import com.trilhamvc.filmes.exception.RegraDeNegocioException;
import com.trilhamvc.filmes.model.Filme;
import com.trilhamvc.filmes.repository.FilmeRepository;

// Nenhum try/catch e nenhuma resposta de erro montada aqui: o Controller só lança
@RestController
@RequestMapping("/filmes")
public class FilmeController {

    private final FilmeRepository repository;

    public FilmeController(FilmeRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Filme> cadastrar(@Valid @RequestBody Filme filme) {
        if (repository.existsByTituloIgnoreCaseAndAnoLancamento(filme.getTitulo(), filme.getAnoLancamento())) {
            throw new RegraDeNegocioException(
                    "ja existe o filme " + filme.getTitulo() + " de " + filme.getAnoLancamento());
        }
        Filme salvo = repository.save(filme);
        return ResponseEntity.created(URI.create("/filmes/" + salvo.getId())).body(salvo);
    }

    @GetMapping
    public List<Filme> listar(@RequestParam(required = false) String genero,
                              @RequestParam(required = false) String diretor,
                              @RequestParam(required = false) Integer anoMinimo) {
        boolean temGenero = genero != null && !genero.isBlank();
        boolean temDiretor = diretor != null && !diretor.isBlank();
        boolean temAno = anoMinimo != null;

        if (temGenero && temDiretor && temAno) {
            return repository.findByGeneroIgnoreCaseAndDiretorContainingIgnoreCaseAndAnoLancamentoGreaterThanEqualOrderByTituloAsc(
                    genero, diretor, anoMinimo);
        }
        if (temGenero && temDiretor) {
            return repository.findByGeneroIgnoreCaseAndDiretorContainingIgnoreCaseOrderByTituloAsc(genero, diretor);
        }
        if (temGenero && temAno) {
            return repository.findByGeneroIgnoreCaseAndAnoLancamentoGreaterThanEqualOrderByTituloAsc(genero, anoMinimo);
        }
        if (temDiretor && temAno) {
            return repository.findByDiretorContainingIgnoreCaseAndAnoLancamentoGreaterThanEqualOrderByTituloAsc(diretor, anoMinimo);
        }
        if (temGenero) {
            return repository.findByGeneroIgnoreCaseOrderByTituloAsc(genero);
        }
        if (temDiretor) {
            return repository.findByDiretorContainingIgnoreCaseOrderByTituloAsc(diretor);
        }
        if (temAno) {
            return repository.findByAnoLancamentoGreaterThanEqualOrderByTituloAsc(anoMinimo);
        }
        return repository.findAllByOrderByTituloAsc();
    }

    // O campo do erro é "inicio": é o parâmetro que o cliente precisa corrigir (ou trocar com o fim)
    @GetMapping("/lancados-entre")
    public List<Filme> listarLancadosEntre(@RequestParam Integer inicio, @RequestParam Integer fim) {
        if (inicio > fim) {
            throw new CampoInvalidoException("inicio", "o inicio deve ser menor ou igual ao fim");
        }
        return repository.findByAnoLancamentoBetweenOrderByAnoLancamentoAsc(inicio, fim);
    }

    @GetMapping("/{id}")
    public Filme buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("filme", id));
    }

    @GetMapping("/{id}/duracao-formatada")
    public String duracaoFormatada(@PathVariable Long id) {
        return repository.findById(id)
                .map(Filme::getDuracaoMinutos)
                .map(minutos -> (minutos / 60) + "h " + (minutos % 60) + "min")
                .orElseThrow(() -> new RecursoNaoEncontradoException("filme", id));
    }

    @PutMapping("/{id}")
    public Filme atualizar(@PathVariable Long id, @Valid @RequestBody Filme dados) {
        Filme existente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("filme", id));
        existente.setTitulo(dados.getTitulo());
        existente.setDiretor(dados.getDiretor());
        existente.setAnoLancamento(dados.getAnoLancamento());
        existente.setDuracaoMinutos(dados.getDuracaoMinutos());
        existente.setGenero(dados.getGenero());
        return repository.save(existente);
    }

    @PatchMapping("/{id}")
    public Filme alterar(@PathVariable Long id, @RequestBody Filme dados) {
        Filme existente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("filme", id));
        if (dados.getTitulo() != null && dados.getTitulo().isBlank()) {
            throw new CampoInvalidoException("titulo", "o titulo e obrigatorio");
        }
        if (dados.getTitulo() != null && dados.getTitulo().length() > 150) {
            throw new CampoInvalidoException("titulo", "o titulo deve ter no maximo 150 caracteres");
        }
        if (dados.getDiretor() != null && dados.getDiretor().isBlank()) {
            throw new CampoInvalidoException("diretor", "o diretor e obrigatorio");
        }
        if (dados.getDiretor() != null && dados.getDiretor().length() > 100) {
            throw new CampoInvalidoException("diretor", "o diretor deve ter no maximo 100 caracteres");
        }
        if (dados.getAnoLancamento() != null && dados.getAnoLancamento() < 1888) {
            throw new CampoInvalidoException("anoLancamento", "o ano de lancamento deve ser 1888 ou depois");
        }
        if (dados.getDuracaoMinutos() != null && dados.getDuracaoMinutos() <= 0) {
            throw new CampoInvalidoException("duracaoMinutos", "a duracao deve ser maior que zero");
        }
        if (dados.getGenero() != null && dados.getGenero().isBlank()) {
            throw new CampoInvalidoException("genero", "o genero e obrigatorio");
        }
        if (dados.getGenero() != null && dados.getGenero().length() > 30) {
            throw new CampoInvalidoException("genero", "o genero deve ter no maximo 30 caracteres");
        }
        if (dados.getTitulo() != null) {
            existente.setTitulo(dados.getTitulo());
        }
        if (dados.getDiretor() != null) {
            existente.setDiretor(dados.getDiretor());
        }
        if (dados.getAnoLancamento() != null) {
            existente.setAnoLancamento(dados.getAnoLancamento());
        }
        if (dados.getDuracaoMinutos() != null) {
            existente.setDuracaoMinutos(dados.getDuracaoMinutos());
        }
        if (dados.getGenero() != null) {
            existente.setGenero(dados.getGenero());
        }
        return repository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("filme", id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
