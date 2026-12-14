package com.example.projetinho.dto.fornecedor_dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FornecedorResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private String telefone;
}
