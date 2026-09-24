package com.trilhamvc.agenda.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.agenda.model.Contato;

public interface ContatoRepository extends JpaRepository<Contato, Long> {
}
