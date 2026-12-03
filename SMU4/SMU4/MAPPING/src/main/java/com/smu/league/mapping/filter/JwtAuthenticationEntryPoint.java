package com.smu.league.mapping.filter;

//import com.smu.league.core.exception.response.DeactivateException;
//import com.smu.league.core.exception.response.PasswordException;
//import com.smu.league.core.exception.response.UsernameException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
//import com.smu.league.mapping.core.exception.UsernameException;
import com.smu.league.feign.exception.response.DeactivateException;
import com.smu.league.feign.exception.response.PasswordException;
import com.smu.league.feign.exception.response.UsernameException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
public class JwtAuthenticationEntryPoint implements ServerAuthenticationEntryPoint {
    @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException ex) {
        String message = "Authentication is missing; please log in first";

        if (ex instanceof UsernameException ||
                ex instanceof PasswordException ||
                ex instanceof DeactivateException) {
            message = ex.getMessage();
        }

        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().set("Charset", "utf-8");

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> response = Map.of(
                "success", false,
                "message", message
        );

        try {
            byte[] bytes = mapper.writeValueAsBytes(response);
            return exchange.getResponse().writeWith(Mono.just(exchange.getResponse()
                    .bufferFactory()
                    .wrap(bytes)));
        } catch (JsonProcessingException e) {
            return Mono.error(e);
        }
    }
}
