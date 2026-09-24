package com.trilhamvc.chamados.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.chamados.model.Setor;

// MODEL (acesso aos dados): os métodos prontos do JpaRepository bastam para setores.
public interface SetorRepository extends JpaRepository<Setor, Long> {
}
