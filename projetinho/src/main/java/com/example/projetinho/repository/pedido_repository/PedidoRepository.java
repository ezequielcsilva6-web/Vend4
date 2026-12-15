package com.example.projetinho.repository.pedido_repository;

import com.example.projetinho.entity.pedido_entity.PedidoEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository <PedidoEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select pedido from PedidoEntity pedido where pedido.id = :id")
    Optional<PedidoEntity> findByIdForUpdate(@Param("id") Long id);
}
