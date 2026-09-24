package com.trilhamvc.cantina.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.cantina.model.Lanche;

public interface LancheRepository extends JpaRepository<Lanche, Long> {
}
