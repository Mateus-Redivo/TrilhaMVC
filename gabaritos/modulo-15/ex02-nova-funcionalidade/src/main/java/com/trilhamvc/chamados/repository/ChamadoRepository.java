package com.trilhamvc.chamados.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.chamados.model.Chamado;
import com.trilhamvc.chamados.model.Prioridade;
import com.trilhamvc.chamados.model.StatusChamado;

// MODEL (acesso aos dados): chamados. Todas as consultas abaixo são query methods
// (módulo 10): o Spring lê o nome do método e escreve o SQL. Nenhuma linha de SQL aqui.
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    // Um parâmetro do tipo enum funciona como qualquer outro: WHERE status = 'ABERTO'
    List<Chamado> findByStatus(StatusChamado status);

    List<Chamado> findByPrioridade(Prioridade prioridade);

    List<Chamado> findByStatusAndPrioridade(StatusChamado status, Prioridade prioridade);

    // "SetorId" atravessa o relacionamento: setor.id. O SQL filtra pela coluna setor_id.
    List<Chamado> findBySetorId(Long setorId);

    List<Chamado> findByTecnicoId(Long tecnicoId);

    // SELECT COUNT(*) ... WHERE status = ?  (usado no GET /chamados/resumo)
    long countByStatus(StatusChamado status);

    // Usado antes de apagar um setor: setor com chamados não pode ser apagado
    boolean existsBySetorId(Long setorId);
}
