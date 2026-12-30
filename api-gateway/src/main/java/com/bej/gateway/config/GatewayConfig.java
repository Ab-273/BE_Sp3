package com.bej.gateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.UUID;

@Configuration
public class GatewayConfig {

    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String forwarded = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return Mono.just(forwarded.split(",")[0].trim());
            }
            var remote = exchange.getRequest().getRemoteAddress();
            return Mono.just(remote != null ? Objects.toString(remote.getAddress().getHostAddress(), "unknown") : "unknown");
        };
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public GlobalFilter correlationIdFilter() {
        return (exchange, chain) -> {
            String correlationId = exchange.getRequest().getHeaders().getFirst("X-Correlation-Id");
            if (correlationId == null || correlationId.isBlank()) {
                correlationId = UUID.randomUUID().toString();
            }
            final String finalId = correlationId;
            ServerHttpRequest mutated = exchange.getRequest().mutate()
                    .header("X-Correlation-Id", finalId)
                    .build();
            exchange.getResponse().getHeaders().add("X-Correlation-Id", finalId);
            return chain.filter(exchange.mutate().request(mutated).build());
        };
    }
}
