package com.example.projetinho.asaas;

import com.example.projetinho.exception.AsaasIntegrationException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;

@Component
public class AsaasClient {

    private final RestClient restClient;
    private final String apiKey;

    public AsaasClient(
            RestClient asaasRestClient,
            @Value("${asaas.api-key:}") String apiKey) {
        this.restClient = asaasRestClient;
        this.apiKey = apiKey;
    }

    public CustomerResponse criarCliente(CustomerRequest request) {
        validarConfiguracao();
        return executar(() -> restClient.post()
                .uri("/v3/customers")
                .body(request)
                .retrieve()
                .body(CustomerResponse.class));
    }

    public PaymentResponse criarCobranca(PaymentRequest request) {
        validarConfiguracao();
        return executar(() -> restClient.post()
                .uri("/v3/payments")
                .body(request)
                .retrieve()
                .body(PaymentResponse.class));
    }

    public PixResponse buscarQrCodePix(String paymentId) {
        validarConfiguracao();
        return executar(() -> restClient.get()
                .uri("/v3/payments/{id}/pixQrCode", paymentId)
                .retrieve()
                .body(PixResponse.class));
    }

    private void validarConfiguracao() {
        if (!StringUtils.hasText(apiKey)) {
            throw new AsaasIntegrationException(
                    "Configure a variável de ambiente ASAAS_API_KEY.");
        }
    }

    private <T> T executar(java.util.function.Supplier<T> chamada) {
        try {
            T resposta = chamada.get();
            if (resposta == null) {
                throw new AsaasIntegrationException("O Asaas retornou uma resposta vazia.");
            }
            return resposta;
        } catch (RestClientResponseException erro) {
            throw new AsaasIntegrationException(
                    "O Asaas recusou a solicitação (HTTP "
                            + erro.getStatusCode().value() + ").", erro);
        } catch (RestClientException erro) {
            throw new AsaasIntegrationException(
                    "Não foi possível se comunicar com o Asaas.", erro);
        }
    }

    public record CustomerRequest(String name, String email, String mobilePhone) {
    }

    public record CustomerResponse(String id) {
    }

    public record PaymentRequest(
            String customer,
            String billingType,
            BigDecimal value,
            String dueDate,
            String description,
            String externalReference) {
    }

    public record PaymentResponse(
            String id,
            String status,
            String billingType,
            BigDecimal value,
            String invoiceUrl,
            String bankSlipUrl) {
    }

    public record PixResponse(
            String encodedImage,
            String payload,
            String expirationDate) {
    }
}
