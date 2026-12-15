package com.example.projetinho.service.item_pedido_service;

import com.example.projetinho.dto.item_pedido_dto.ItemPedidoDTO;
import com.example.projetinho.entity.produto_entity.Produto;
import com.example.projetinho.entity.item_pedido_entity.ItemPedidoEntity;
import com.example.projetinho.entity.pedido_entity.PedidoEntity;
import com.example.projetinho.repository.item_pedido_repository.ItemPedidoRepository;
import com.example.projetinho.repository.pedido_repository.PedidoRepository;
import com.example.projetinho.repository.produto_repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemPedidoService {

    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional
    public ItemPedidoDTO adicionarItem(Long pedidoId, ItemPedidoDTO dto) {
        PedidoEntity pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        if (!"PENDENTE".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "Só é possível alterar itens de pedidos pendentes.");
        }
        if (dto == null || dto.getProdutoId() == null) {
            throw new IllegalArgumentException("O produto é obrigatório.");
        }
        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        Produto produto = produtoRepository.findByIdForUpdate(dto.getProdutoId())
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
        if (produto.getQuantidade() < dto.getQuantidade()) {
            throw new IllegalArgumentException(
                    "Estoque insuficiente para o produto " + produto.getNome() + ".");
        }

        ItemPedidoEntity item = new ItemPedidoEntity();
        item.setProduto(produto);
        item.setQuantidade(dto.getQuantidade());
        item.setPrecoUnitario(produto.getPreco());
        produto.setQuantidade(produto.getQuantidade() - dto.getQuantidade());
        pedido.adicionarItem(item);
        pedido.calcularTotal();
        pedidoRepository.save(pedido);
        return converterParaDTO(item);
    }

    @Transactional(readOnly = true)
    public ItemPedidoDTO buscarPorId(Long id) {
        ItemPedidoEntity item = itemPedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado."));
        return converterParaDTO(item);
    }

    @Transactional(readOnly = true)
    public List<ItemPedidoDTO> listarPorPedido(Long pedidoId) {
        if (!pedidoRepository.existsById(pedidoId)) {
            throw new IllegalArgumentException("Pedido não encontrado.");
        }
        return itemPedidoRepository.findByPedido_Id(pedidoId).stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional
    public void excluir(Long id) {
        ItemPedidoEntity item = itemPedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado."));
        PedidoEntity pedido = item.getPedido();
        if (!"PENDENTE".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "Só é possível alterar itens de pedidos pendentes.");
        }

        Produto produto = produtoRepository.findByIdForUpdate(item.getProduto().getId())
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
        produto.setQuantidade(produto.getQuantidade() + item.getQuantidade());
        pedido.getItens().remove(item);
        pedido.calcularTotal();
        itemPedidoRepository.delete(item);
        pedidoRepository.save(pedido);
    }

    private ItemPedidoDTO converterParaDTO(ItemPedidoEntity item) {
        return new ItemPedidoDTO(
                item.getId(),
                item.getPedido().getId(),
                item.getProduto().getId(),
                item.getQuantidade(),
                item.getPrecoUnitario());
    }
}
