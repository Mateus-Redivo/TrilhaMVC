package com.trilhamvc.eventos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.eventos.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, Long> {
}
