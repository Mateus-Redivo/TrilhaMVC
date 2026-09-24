package com.trilhamvc.chamados.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.chamados.model.Comentario;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    // Os comentários de um chamado, do mais antigo para o mais novo
    List<Comentario> findByChamadoIdOrderByDataCriacaoAsc(Long chamadoId);

    // O comentário X do chamado Y: comentário de outro chamado volta vazio
    Optional<Comentario> findByIdAndChamadoId(Long id, Long chamadoId);

    // Usado antes de apagar um chamado
    boolean existsByChamadoId(Long chamadoId);
}
