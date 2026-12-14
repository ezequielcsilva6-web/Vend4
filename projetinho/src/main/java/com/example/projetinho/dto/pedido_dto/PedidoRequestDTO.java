package com.example.projetinho.dto.pedido_dto;

import com.example.projetinho.dto.item_pedido_dto.ItemPedidoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoRequestDTO {

    @NotNull(message = "O cliente é obrigatório.")
    private Long clienteId;

    @NotEmpty(message = "O pedido precisa ter pelo menos um item.")
    @Valid
    private List<ItemPedidoDTO> itens;
}