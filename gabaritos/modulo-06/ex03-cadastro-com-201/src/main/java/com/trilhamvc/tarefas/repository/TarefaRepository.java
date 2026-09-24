package com.trilhamvc.tarefas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.tarefas.model.Tarefa;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
}
