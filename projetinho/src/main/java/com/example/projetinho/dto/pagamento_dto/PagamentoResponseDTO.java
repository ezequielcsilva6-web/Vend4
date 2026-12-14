package com.example.projetinho.dto.pagamento_dto;

import java.math.BigDecimal;

public record PagamentoResponseDTO(
        Long pedidoId,
        String idAsaas,
        String status,
        String formaPagamento,
        BigDecimal valor,
        String urlFatura,
        String urlBoleto,
        String copiaEColaPix,
        String imagemQrCodePix) {
}
