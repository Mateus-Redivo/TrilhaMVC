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

import com.trilhamvc.filmes.model.Filme;
import com.trilhamvc.filmes.repository.FilmeRepository;

@RestController
@RequestMapping("/filmes")
public class FilmeController {

    private final FilmeRepository repository;

    public FilmeController(FilmeRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Filme> cadastrar(@Valid @RequestBody Filme filme) {
        Filme salvo = repository.save(filme);
        return ResponseEntity.created(URI.create("/filmes/" + salvo.getId())).body(salvo);
    }

    // Os três parâmetros são opcionais. Texto vazio conta como "não veio".
    // Cada combinação de "veio / não veio" chama um query method diferente.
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

    // O if continua: as anotações validam os atributos de um objeto do corpo,
    // e aqui a regra compara dois parâmetros da URL entre si
    @GetMapping("/lancados-entre")
    public ResponseEntity<?> listarLancadosEntre(@RequestParam Integer inicio, @RequestParam Integer fim) {
        if (inicio > fim) {
            return ResponseEntity.badRequest().body("Erro: o inicio deve ser menor ou igual ao fim");
        }
        return ResponseEntity.ok(repository.findByAnoLancamentoBetweenOrderByAnoLancamentoAsc(inicio, fim));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Filme> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/duracao-formatada")
    public ResponseEntity<String> duracaoFormatada(@PathVariable Long id) {
        return repository.findById(id)
                .map(Filme::getDuracaoMinutos)
                .map(minutos -> (minutos / 60) + "h " + (minutos % 60) + "min")
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Filme> atualizar(@PathVariable Long id, @Valid @RequestBody Filme dados) {
        return repository.findById(id)
                .map(existente -> {
                    existente.setTitulo(dados.getTitulo());
                    existente.setDiretor(dados.getDiretor());
                    existente.setAnoLancamento(dados.getAnoLancamento());
                    existente.setDuracaoMinutos(dados.getDuracaoMinutos());
                    existente.setGenero(dados.getGenero());
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Sem @Valid: o corpo do PATCH é parcial, e as regras de obrigatório recusariam
    // um pedido correto como { "genero": "Drama" }. Confere só o que veio.
    @PatchMapping("/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Filme dados) {
        if (dados.getTitulo() != null && dados.getTitulo().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o titulo e obrigatorio");
        }
        if (dados.getTitulo() != null && dados.getTitulo().length() > 150) {
            return ResponseEntity.badRequest().body("Erro: o titulo deve ter no maximo 150 caracteres");
        }
        if (dados.getDiretor() != null && dados.getDiretor().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o diretor e obrigatorio");
        }
        if (dados.getDiretor() != null && dados.getDiretor().length() > 100) {
            return ResponseEntity.badRequest().body("Erro: o diretor deve ter no maximo 100 caracteres");
        }
        if (dados.getAnoLancamento() != null && dados.getAnoLancamento() < 1888) {
            return ResponseEntity.badRequest().body("Erro: o ano de lancamento deve ser 1888 ou depois");
        }
        if (dados.getDuracaoMinutos() != null && dados.getDuracaoMinutos() <= 0) {
            return ResponseEntity.badRequest().body("Erro: a duracao deve ser maior que zero");
        }
        if (dados.getGenero() != null && dados.getGenero().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o genero e obrigatorio");
        }
        if (dados.getGenero() != null && dados.getGenero().length() > 30) {
            return ResponseEntity.badRequest().body("Erro: o genero deve ter no maximo 30 caracteres");
        }
        return repository.findById(id)
                .map(existente -> {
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
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
