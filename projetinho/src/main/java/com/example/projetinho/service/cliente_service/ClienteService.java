package com.example.projetinho.service.cliente_service;

import com.example.projetinho.dto.cliente_dto.ClienteRequestDTO;
import com.example.projetinho.dto.cliente_dto.ClienteResponseDTO;
import com.example.projetinho.entity.cliente_entity.ClienteEntity;
import com.example.projetinho.repository.cliente_repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repository;

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarTodos() {
        return repository.findAll().stream().map(this::paraDTO).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        return paraDTO(repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado.")));
    }

    @Transactional
    public ClienteResponseDTO salvar(ClienteRequestDTO dto) {
        if (repository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Já existe um cliente com esse email.");
        }
        if (repository.existsByTelefone(dto.getTelefone())) {
            throw new IllegalArgumentException("Já existe um cliente com esse telefone.");
        }
        ClienteEntity cliente = new ClienteEntity();
        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        return paraDTO(repository.save(cliente));
    }

    @Transactional
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto) {
        ClienteEntity cliente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
        repository.findByEmail(dto.getEmail()).ifPresent(outro -> {
            if (!outro.getId().equals(id)) {
                throw new IllegalArgumentException("Já existe um cliente com esse email.");
            }
        });
        if (repository.existsByTelefone(dto.getTelefone())
                && !cliente.getTelefone().equals(dto.getTelefone())) {
            throw new IllegalArgumentException("Já existe um cliente com esse telefone.");
        }
        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        return paraDTO(repository.save(cliente));
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        repository.deleteById(id);
    }

    private ClienteResponseDTO paraDTO(ClienteEntity cliente) {
        return new ClienteResponseDTO(cliente.getId(), cliente.getNome(),
                cliente.getEmail(), cliente.getTelefone());
    }
}