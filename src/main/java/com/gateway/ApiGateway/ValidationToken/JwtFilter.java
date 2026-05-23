package com.gateway.ApiGateway.ValidationToken;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtFilter implements GlobalFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        String auth = exchange.getRequest()
                .getHeaders()
                .getFirst("Authorization");

        if (auth == null || !auth.startsWith("Bearer ")) {
            return chain.filter(exchange);
        }

        String token = auth.substring(7);

        String role = JwtUtil.getRole(token);
        String user = JwtUtil.getUsername(token);

        // 🔥 IMPORTANT: create NEW request properly
        ServerWebExchange modified = exchange.mutate()
                .request(builder -> builder
                        .headers(headers -> {
                            headers.add("X-User", user);
                            headers.add("X-Role", role);
                        })
                )
                .build();

        return chain.filter(modified);
    }
}