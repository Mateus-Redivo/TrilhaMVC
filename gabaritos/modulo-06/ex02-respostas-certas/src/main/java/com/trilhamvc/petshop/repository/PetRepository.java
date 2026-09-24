package com.trilhamvc.petshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.petshop.model.Pet;

public interface PetRepository extends JpaRepository<Pet, Long> {
}
