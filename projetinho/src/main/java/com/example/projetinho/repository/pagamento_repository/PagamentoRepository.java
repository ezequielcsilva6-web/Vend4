package com.example.projetinho.repository.pagamento_repository;

import com.example.projetinho.entity.pagamento_entity.PagamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PagamentoRepository extends JpaRepository<PagamentoEntity, Long> {
    Optional<PagamentoEntity> findByPedido_Id(Long pedidoId);
    Optional<PagamentoEntity> findByAsaasPaymentId(String asaasPaymentId);
}
