package com.trilhamvc.servicos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.servicos.model.Servico;

public interface ServicoRepository extends JpaRepository<Servico, Long> {
}
