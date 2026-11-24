package com.smu.league.operations.auth.core.config;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class JwtContextFilter implements WebFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String JWT_TOKEN_CONTEXT_KEY = "jwtToken";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(AUTHORIZATION_HEADER);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return chain.filter(exchange).contextWrite(context -> context.put(JWT_TOKEN_CONTEXT_KEY, token));
        }
        return chain.filter(exchange);
    }
}
