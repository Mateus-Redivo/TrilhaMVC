package com.trilhamvc.bicicletas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.bicicletas.model.Bicicleta;

public interface BicicletaRepository extends JpaRepository<Bicicleta, Long> {
}
