package com.example.projetinho.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiInfoController {

    @GetMapping("/")
    public Map<String, Object> info() {
        return Map.of(
                "name", "SB Vendas API",
                "status", "running",
                "endpoints", Map.of(
                        "clientes", "/clientes",
                        "categorias", "/categorias",
                        "fornecedores", "/fornecedores",
                        "produtos", "/produtos",
                        "pedidos", "/pedidos",
                        "itens-pedido", "/itens-pedido",
                        "pagamentos", "/pagamentos",
                        "webhook-asaas", "/webhooks/asaas"
                )
        );
    }
}
