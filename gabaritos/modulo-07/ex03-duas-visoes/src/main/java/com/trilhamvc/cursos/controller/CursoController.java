package com.trilhamvc.cursos.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.cursos.dto.CursoResumo;
import com.trilhamvc.cursos.model.Curso;
import com.trilhamvc.cursos.repository.CursoRepository;

@RestController
@RequestMapping("/cursos")
public class CursoController {

    private final CursoRepository repository;

    public CursoController(CursoRepository repository) {
        this.repository = repository;
    }

    // Visão resumida: cada Curso é copiado para um CursoResumo antes de sair
    @GetMapping
    public List<CursoResumo> listar() {
        List<CursoResumo> resumos = new ArrayList<>();
        for (Curso curso : repository.findAll()) {
            resumos.add(new CursoResumo(curso));
        }
        return resumos;
    }

    // Visão completa: a própria entidade
    @GetMapping("/{id}")
    public ResponseEntity<Curso> buscar(@PathVariable Long id) {
        Curso curso = repository.findById(id).orElse(null);
        if (curso == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(curso);
    }
}
