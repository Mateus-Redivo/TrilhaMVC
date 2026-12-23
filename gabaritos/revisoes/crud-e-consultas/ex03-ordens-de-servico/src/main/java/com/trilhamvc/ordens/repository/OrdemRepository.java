package com.trilhamvc.ordens.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.ordens.model.Ordem;

public interface OrdemRepository extends JpaRepository<Ordem, Long> {

    List<Ordem> findBySituacao(String situacao);

    List<Ordem> findByClienteContainingIgnoreCase(String cliente);

    List<Ordem> findBySituacaoAndClienteContainingIgnoreCase(String situacao, String cliente);
}
