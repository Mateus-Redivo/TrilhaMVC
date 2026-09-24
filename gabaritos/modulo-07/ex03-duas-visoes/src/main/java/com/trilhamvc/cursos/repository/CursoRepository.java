package com.trilhamvc.cursos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.cursos.model.Curso;

public interface CursoRepository extends JpaRepository<Curso, Long> {
}
