package com.example.projetinho.controller.fornecedor_controller;

import com.example.projetinho.dto.fornecedor_dto.FornecedorRequestDTO;
import com.example.projetinho.dto.fornecedor_dto.FornecedorResponseDTO;
import com.example.projetinho.service.fornecedor_service.FornecedorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/fornecedores", "/Fornecedores"})
public class FornecedorController {

    @Autowired
    private FornecedorService service;

    @GetMapping
    public ResponseEntity<List<FornecedorResponseDTO>> listarTodos() {
        return ResponseEntity
                .ok()
                .body(service.listarTodos());
    }

    @PostMapping
    public ResponseEntity<Map<?, ?>> salvar(
            @Valid @RequestBody FornecedorRequestDTO dto) {

        service.salvar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "mensagem",
                        "Fornecedor salvo com sucesso!"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<?, ?>> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody FornecedorRequestDTO dto) {

        service.atualizar(id, dto);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(Map.of(
                        "mensagem",
                        "Fornecedor atualizado com sucesso!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<?, ?>> excluir(
            @PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(Map.of(
                        "mensagem",
                        "Fornecedor removido com sucesso!"));
    }
}