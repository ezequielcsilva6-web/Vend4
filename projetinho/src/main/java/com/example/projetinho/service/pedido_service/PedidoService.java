package com.example.projetinho.service.pedido_service;

import com.example.projetinho.dto.item_pedido_dto.ItemPedidoDTO;
import com.example.projetinho.dto.pedido_dto.PedidoRequestDTO;
import com.example.projetinho.dto.pedido_dto.PedidoResponseDTO;
import com.example.projetinho.entity.cliente_entity.ClienteEntity;
import com.example.projetinho.entity.produto_entity.Produto;
import com.example.projetinho.entity.item_pedido_entity.ItemPedidoEntity;
import com.example.projetinho.entity.pedido_entity.PedidoEntity;
import com.example.projetinho.repository.cliente_repository.ClienteRepository;
import com.example.projetinho.repository.pedido_repository.PedidoRepository;
import com.example.projetinho.repository.produto_repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(this::converterParaResponse)
                .toList();
    }

    @Transactional
    public PedidoResponseDTO criar(PedidoRequestDTO dto) {
        if (dto == null || dto.getClienteId() == null) {
            throw new IllegalArgumentException("O cliente é obrigatório.");
        }
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new IllegalArgumentException("O pedido precisa ter pelo menos um item.");
        }

        ClienteEntity cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));

        PedidoEntity pedido = new PedidoEntity();
        pedido.setCliente(cliente);
        pedido.setData(LocalDate.now());
        pedido.setStatus("PENDENTE");
        pedido.setTotal(BigDecimal.ZERO);

        for (ItemPedidoDTO itemDTO : dto.getItens()) {
            if (itemDTO == null || itemDTO.getProdutoId() == null) {
                throw new IllegalArgumentException("O produto de cada item é obrigatório.");
            }
            if (itemDTO.getQuantidade() == null || itemDTO.getQuantidade() <= 0) {
                throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
            }

            Produto produto = produtoRepository.findByIdForUpdate(itemDTO.getProdutoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Produto não encontrado: " + itemDTO.getProdutoId()));
            if (produto.getQuantidade() < itemDTO.getQuantidade()) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente para o produto " + produto.getNome() + ".");
            }

            ItemPedidoEntity item = new ItemPedidoEntity();
            item.setProduto(produto);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(produto.getPreco());
            produto.setQuantidade(produto.getQuantidade() - itemDTO.getQuantidade());
            pedido.adicionarItem(item);
        }

        pedido.calcularTotal();
        return converterParaResponse(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Long id) {
        PedidoEntity pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        return converterParaResponse(pedido);
    }

    private PedidoResponseDTO converterParaResponse(PedidoEntity pedido) {
        List<ItemPedidoDTO> itensDTO = pedido.getItens().stream()
                .map(item -> new ItemPedidoDTO(
                        item.getId(),
                        pedido.getId(),
                        item.getProduto().getId(),
                        item.getQuantidade(),
                        item.getPrecoUnitario()))
                .toList();

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getData(),
                pedido.getStatus(),
                pedido.getCliente().getId(),
                pedido.getTotal(),
                itensDTO);
    }
}
