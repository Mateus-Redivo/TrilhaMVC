package com.trilhamvc.pecas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.pecas.model.Peca;

public interface PecaRepository extends JpaRepository<Peca, Long> {
}
