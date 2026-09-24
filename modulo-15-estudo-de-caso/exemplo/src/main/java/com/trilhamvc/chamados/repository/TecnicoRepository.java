package com.trilhamvc.chamados.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.chamados.model.Tecnico;

// MODEL (acesso aos dados): técnicos.
public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {

    // "existe algum técnico com este e-mail, ignorando maiúsculas?"
    // Usado no POST para responder 409 antes que o banco recuse o e-mail repetido.
    boolean existsByEmailIgnoreCase(String email);
}
