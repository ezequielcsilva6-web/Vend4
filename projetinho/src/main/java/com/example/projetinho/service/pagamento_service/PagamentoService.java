package com.example.projetinho.service.pagamento_service;

import com.example.projetinho.asaas.AsaasClient;
import com.example.projetinho.dto.pagamento_dto.PagamentoResponseDTO;
import com.example.projetinho.entity.cliente_entity.ClienteEntity;
import com.example.projetinho.entity.pagamento_entity.PagamentoEntity;
import com.example.projetinho.entity.pedido_entity.PedidoEntity;
import com.example.projetinho.exception.AsaasIntegrationException;
import com.example.projetinho.repository.cliente_repository.ClienteRepository;
import com.example.projetinho.repository.pagamento_repository.PagamentoRepository;
import com.example.projetinho.repository.pedido_repository.PedidoRepository;
import com.example.projetinho.repository.produto_repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final AsaasClient asaasClient;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final ProdutoRepository produtoRepository;

    @Value("${asaas.webhook-token:}")
    private String webhookToken;

    @Transactional
    public PagamentoResponseDTO criarCobranca(Long pedidoId, String formaPagamento) {
        PedidoEntity pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));

        var pagamentoExistente = pagamentoRepository.findByPedido_Id(pedidoId);
        if (pagamentoExistente.isPresent()) {
            PagamentoEntity existente = pagamentoExistente.get();
            if (!existente.getFormaPagamento().equals(formaPagamento)) {
                throw new IllegalArgumentException(
                        "Já existe uma cobrança para este pedido com outra forma de pagamento.");
            }
            return paraResposta(existente, true);
        }
        if (!"PENDENTE".equals(pedido.getStatus())) {
            throw new IllegalArgumentException(
                    "Só é possível cobrar pedidos com status PENDENTE.");
        }
        if (pedido.getTotal() == null || pedido.getTotal().signum() <= 0) {
            throw new IllegalArgumentException(
                    "O valor do pedido precisa ser maior que zero.");
        }

        ClienteEntity cliente = pedido.getCliente();
        if (cliente.getAsaasCustomerId() == null) {
            AsaasClient.CustomerResponse clienteAsaas = asaasClient.criarCliente(
                    new AsaasClient.CustomerRequest(
                            cliente.getNome(), cliente.getEmail(), cliente.getTelefone()));
            if (clienteAsaas.id() == null || clienteAsaas.id().isBlank()) {
                throw new AsaasIntegrationException("O Asaas não retornou o ID do cliente.");
            }
            cliente.setAsaasCustomerId(clienteAsaas.id());
            clienteRepository.save(cliente);
        }

        LocalDate vencimento = LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusDays(1);
        AsaasClient.PaymentResponse cobranca = asaasClient.criarCobranca(
                new AsaasClient.PaymentRequest(
                        cliente.getAsaasCustomerId(),
                        formaPagamento,
                        pedido.getTotal(),
                        vencimento.toString(),
                        "Pedido #" + pedido.getId(),
                        pedido.getId().toString()));

        if (cobranca.id() == null || cobranca.id().isBlank()
                || cobranca.status() == null || cobranca.status().isBlank()) {
            throw new AsaasIntegrationException(
                    "O Asaas não retornou os dados necessários da cobrança.");
        }

        PagamentoEntity pagamento = new PagamentoEntity();
        pagamento.setPedido(pedido);
        pagamento.setAsaasPaymentId(cobranca.id());
        pagamento.setStatus(cobranca.status());
        pagamento.setFormaPagamento(formaPagamento);
        pagamento.setValor(pedido.getTotal());
        pagamento.setUrlFatura(cobranca.invoiceUrl());
        pagamento.setUrlBoleto(cobranca.bankSlipUrl());
        return paraResposta(pagamentoRepository.save(pagamento), true);
    }

    @Transactional(readOnly = true)
    public PagamentoResponseDTO buscarPorPedido(Long pedidoId) {
        PagamentoEntity pagamento = pagamentoRepository.findByPedido_Id(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ainda não existe cobrança para este pedido."));
        return paraResposta(pagamento, true);
    }

    @Transactional
    public void processarWebhook(String token, AsaasWebhookRequest evento) {
        if (webhookToken == null || webhookToken.isBlank()
                || token == null || !java.security.MessageDigest.isEqual(
                        webhookToken.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                        token.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Token do webhook inválido.");
        }
        if (evento == null || evento.payment() == null || evento.payment().id() == null) {
            throw new IllegalArgumentException("Evento de pagamento inválido.");
        }

        PagamentoEntity pagamento = pagamentoRepository
                .findByAsaasPaymentId(evento.payment().id())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cobrança não encontrada para o evento recebido."));
        pagamento.setStatus(evento.payment().status() == null
                ? evento.event() : evento.payment().status());

        if ("PAYMENT_RECEIVED".equals(evento.event())) {
            pagamento.getPedido().setStatus("PAGO");
        } else if ("PAYMENT_OVERDUE".equals(evento.event())
                && "PENDENTE".equals(pagamento.getPedido().getStatus())) {
            pagamento.getPedido().setStatus("VENCIDO");
        } else if ("PAYMENT_REFUNDED".equals(evento.event())) {
            pagamento.getPedido().setStatus("ESTORNADO");
        } else if ("PAYMENT_PARTIALLY_REFUNDED".equals(evento.event())) {
            pagamento.getPedido().setStatus("ESTORNADO_PARCIAL");
        } else if ("PAYMENT_DELETED".equals(evento.event())
                && ("PENDENTE".equals(pagamento.getPedido().getStatus())
                || "VENCIDO".equals(pagamento.getPedido().getStatus()))) {
            restaurarEstoque(pagamento.getPedido());
            pagamento.getPedido().setStatus("CANCELADO");
        }
    }

    private void restaurarEstoque(PedidoEntity pedido) {
        pedido.getItens().forEach(item -> {
            var produto = item.getProduto();
            produto.setQuantidade(produto.getQuantidade() + item.getQuantidade());
            produtoRepository.save(produto);
        });
    }

    private PagamentoResponseDTO paraResposta(PagamentoEntity pagamento, boolean incluirPix) {
        String copiaECola = null;
        String imagemQrCode = null;
        if (incluirPix && "PIX".equals(pagamento.getFormaPagamento())) {
            AsaasClient.PixResponse pix = asaasClient.buscarQrCodePix(
                    pagamento.getAsaasPaymentId());
            copiaECola = pix.payload();
            imagemQrCode = pix.encodedImage();
        }
        return new PagamentoResponseDTO(
                pagamento.getPedido().getId(),
                pagamento.getAsaasPaymentId(),
                pagamento.getStatus(),
                pagamento.getFormaPagamento(),
                pagamento.getValor(),
                pagamento.getUrlFatura(),
                pagamento.getUrlBoleto(),
                copiaECola,
                imagemQrCode);
    }

    public record AsaasWebhookRequest(String id, String event, WebhookPayment payment) {
    }

    public record WebhookPayment(String id, String status) {
    }
}
