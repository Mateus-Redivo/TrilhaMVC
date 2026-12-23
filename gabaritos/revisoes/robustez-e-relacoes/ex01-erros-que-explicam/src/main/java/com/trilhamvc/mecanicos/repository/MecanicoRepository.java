package com.trilhamvc.mecanicos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.mecanicos.model.Mecanico;

public interface MecanicoRepository extends JpaRepository<Mecanico, Long> {

    boolean existsByMatricula(String matricula);
}
