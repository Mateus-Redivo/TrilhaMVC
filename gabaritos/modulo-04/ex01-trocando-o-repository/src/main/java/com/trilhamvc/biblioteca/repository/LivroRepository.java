package com.trilhamvc.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.biblioteca.model.Livro;

// O contarPublicadosAntesDe do módulo 02 não tem equivalente pronto no JpaRepository.
// Ele volta no módulo 10, como uma consulta declarada aqui mesmo.
public interface LivroRepository extends JpaRepository<Livro, Long> {
}
