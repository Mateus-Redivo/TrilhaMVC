package com.trilhamvc.clientes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trilhamvc.clientes.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
