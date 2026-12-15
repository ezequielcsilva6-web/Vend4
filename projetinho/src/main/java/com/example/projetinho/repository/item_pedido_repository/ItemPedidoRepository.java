package com.example.projetinho.repository.item_pedido_repository;

import com.example.projetinho.entity.item_pedido_entity.ItemPedidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemPedidoRepository
        extends JpaRepository<ItemPedidoEntity, Long> {

    List<ItemPedidoEntity> findByPedido_Id(Long pedidoId);
}