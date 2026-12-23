package com.trilhamvc.estoque.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.estoque.model.Peca;

public interface PecaRepository extends JpaRepository<Peca, Long> {

    List<Peca> findAllByOrderByNomeAsc();

    List<Peca> findByNomeContainingIgnoreCase(String nome);

    List<Peca> findByEstoqueLessThanOrderByEstoqueAsc(Integer limite);

    List<Peca> findByMarcaIgnoreCase(String marca);
}
