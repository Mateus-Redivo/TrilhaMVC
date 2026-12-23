package com.trilhamvc.donos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.donos.model.Bicicleta;

public interface BicicletaRepository extends JpaRepository<Bicicleta, Long> {

    List<Bicicleta> findByDonoId(Long donoId);

    boolean existsByDonoId(Long donoId);
}
