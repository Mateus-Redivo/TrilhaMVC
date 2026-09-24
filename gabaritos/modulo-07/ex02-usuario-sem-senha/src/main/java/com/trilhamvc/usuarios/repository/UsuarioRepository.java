package com.trilhamvc.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.usuarios.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
