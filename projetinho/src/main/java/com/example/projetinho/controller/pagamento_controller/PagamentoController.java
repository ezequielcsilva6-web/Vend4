package com.example.projetinho.controller.pagamento_controller;

import com.example.projetinho.dto.pagamento_dto.PagamentoRequestDTO;
import com.example.projetinho.dto.pagamento_dto.PagamentoResponseDTO;
import com.example.projetinho.service.pagamento_service.PagamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PostMapping("/pedido/{pedidoId}")
    public ResponseEntity<PagamentoResponseDTO> criar(
            @PathVariable Long pedidoId,
            @Valid @RequestBody PagamentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                pagamentoService.criarCobranca(pedidoId, dto.getFormaPagamento()));
    }

    @GetMapping("/pedido/{pedidoId}")
    public PagamentoResponseDTO buscarPorPedido(@PathVariable Long pedidoId) {
        return pagamentoService.buscarPorPedido(pedidoId);
    }
}
