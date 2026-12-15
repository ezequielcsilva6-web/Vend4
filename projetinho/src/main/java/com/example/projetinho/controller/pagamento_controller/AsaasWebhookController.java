package com.example.projetinho.controller.pagamento_controller;

import com.example.projetinho.service.pagamento_service.PagamentoService;
import com.example.projetinho.service.pagamento_service.PagamentoService.AsaasWebhookRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhooks/asaas")
@RequiredArgsConstructor
public class AsaasWebhookController {

    private final PagamentoService pagamentoService;

    @PostMapping
    public ResponseEntity<Void> receber(
            @RequestHeader(value = "asaas-access-token", required = false) String token,
            @RequestBody AsaasWebhookRequest evento) {
        pagamentoService.processarWebhook(token, evento);
        return ResponseEntity.ok().build();
    }
}
