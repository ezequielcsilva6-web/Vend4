package com.example.projetinho.repository.categoria_repository;

import com.example.projetinho.entity.categoria_entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNome(String nome);
}
