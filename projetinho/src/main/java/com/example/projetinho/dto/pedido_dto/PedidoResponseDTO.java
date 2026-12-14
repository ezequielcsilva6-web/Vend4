package com.example.projetinho.dto.pedido_dto;

import com.example.projetinho.dto.item_pedido_dto.ItemPedidoDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoResponseDTO {
    private Long id;

    private LocalDate data;

    private String status;

    private Long clienteId;

    private BigDecimal total;

    private List<ItemPedidoDTO> itens;
}
