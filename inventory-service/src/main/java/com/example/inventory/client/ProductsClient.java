package com.example.inventory.client;

import com.example.inventory.jsonapi.SingleResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Component
public class ProductsClient {
    private final WebClient webClient;
    private final String apiKey;
    private final String baseUrl;

    public ProductsClient(@Value("${products.base-url}") String baseUrl,
                          @Value("${internal.api.key}") String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 300, multiplier = 2.0))
    public Map<String, Object> getProductById(String id) {
        SingleResponse response = this.webClient.get()
                .uri("/internal/products/{id}", id)
                .header("X-API-KEY", apiKey)
                .retrieve()
                .bodyToMono(SingleResponse.class)
                .timeout(Duration.ofSeconds(2))
                .onErrorResume(ex -> Mono.error(new RuntimeException("Error comunicando con products-service", ex)))
                .block();
        if (response == null || response.data() == null) {
            throw new RuntimeException("Producto no encontrado");
        }
        return response.data().attributes();
    }
}
