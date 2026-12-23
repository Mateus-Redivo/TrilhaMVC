package com.trilhamvc.donos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.donos.model.Dono;

public interface DonoRepository extends JpaRepository<Dono, Long> {
}
