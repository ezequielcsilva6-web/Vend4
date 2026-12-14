package com.example.projetinho.entity.pagamento_entity;

import com.example.projetinho.entity.pedido_entity.PedidoEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tab_pagamento")
@Getter
@Setter
@NoArgsConstructor
public class PagamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private PedidoEntity pedido;

    @Column(name = "asaas_payment_id", nullable = false, unique = true)
    private String asaasPaymentId;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String formaPagamento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    private String urlFatura;

    private String urlBoleto;
}
