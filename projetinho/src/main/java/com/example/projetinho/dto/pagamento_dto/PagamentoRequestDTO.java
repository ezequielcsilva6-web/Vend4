package com.example.projetinho.dto.pagamento_dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PagamentoRequestDTO {

    @NotBlank(message = "A forma de pagamento é obrigatória.")
    @Pattern(regexp = "PIX|BOLETO|CREDIT_CARD",
            message = "Use PIX, BOLETO ou CREDIT_CARD.")
    private String formaPagamento;
}
