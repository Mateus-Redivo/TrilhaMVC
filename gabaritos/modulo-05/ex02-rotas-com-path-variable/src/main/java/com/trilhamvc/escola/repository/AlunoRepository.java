package com.trilhamvc.escola.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.escola.model.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {
}
