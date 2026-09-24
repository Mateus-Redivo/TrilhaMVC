package com.trilhamvc.filmes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.filmes.model.Filme;

// Três filtros opcionais = 2 x 2 x 2 = 8 combinações = 8 query methods.
// Repare como os nomes crescem: é a "explosão" que o DISCUSSAO.md comenta.
public interface FilmeRepository extends JpaRepository<Filme, Long> {

    // nenhum filtro
    List<Filme> findAllByOrderByTituloAsc();

    // um filtro
    List<Filme> findByGeneroIgnoreCaseOrderByTituloAsc(String genero);

    List<Filme> findByDiretorContainingIgnoreCaseOrderByTituloAsc(String diretor);

    List<Filme> findByAnoLancamentoGreaterThanEqualOrderByTituloAsc(Integer anoMinimo);

    // dois filtros
    List<Filme> findByGeneroIgnoreCaseAndDiretorContainingIgnoreCaseOrderByTituloAsc(
            String genero, String diretor);

    List<Filme> findByGeneroIgnoreCaseAndAnoLancamentoGreaterThanEqualOrderByTituloAsc(
            String genero, Integer anoMinimo);

    List<Filme> findByDiretorContainingIgnoreCaseAndAnoLancamentoGreaterThanEqualOrderByTituloAsc(
            String diretor, Integer anoMinimo);

    // os três filtros
    List<Filme> findByGeneroIgnoreCaseAndDiretorContainingIgnoreCaseAndAnoLancamentoGreaterThanEqualOrderByTituloAsc(
            String genero, String diretor, Integer anoMinimo);

    // continua do exercício 02
    List<Filme> findByAnoLancamentoBetweenOrderByAnoLancamentoAsc(Integer inicio, Integer fim);

    // Regra do 409: o mesmo título pode existir em anos diferentes (refilmagens), no mesmo ano não
    boolean existsByTituloIgnoreCaseAndAnoLancamento(String titulo, Integer anoLancamento);
}
