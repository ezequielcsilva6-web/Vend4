package com.example.projetinho.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Configuration
public class AsaasConfig {

    @Bean
    RestClient asaasRestClient(
            @Value("${asaas.base-url}") String baseUrl,
            @Value("${asaas.api-key:}") String apiKey) {
        RestClient.Builder configured = RestClient.builder().baseUrl(baseUrl);
        if (StringUtils.hasText(apiKey)) {
            configured.defaultHeader("access_token", apiKey);
        }
        return configured.build();
    }
}
