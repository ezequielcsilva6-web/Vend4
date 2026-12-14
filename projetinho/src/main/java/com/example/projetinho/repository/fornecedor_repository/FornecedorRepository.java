package com.example.projetinho.repository.fornecedor_repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.projetinho.entity.fornecedor_entity.FornecedorEntity;

import java.util.Optional;

public interface FornecedorRepository
        extends JpaRepository<FornecedorEntity, Long> {

    Optional<FornecedorEntity> findByEmail(String email);
}