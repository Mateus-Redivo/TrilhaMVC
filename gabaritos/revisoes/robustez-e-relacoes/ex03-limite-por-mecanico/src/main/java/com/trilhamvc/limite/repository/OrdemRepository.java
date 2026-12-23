package com.trilhamvc.limite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.limite.model.Ordem;

public interface OrdemRepository extends JpaRepository<Ordem, Long> {

    long countByMecanicoIdAndConcluidaFalse(Long mecanicoId);
}
