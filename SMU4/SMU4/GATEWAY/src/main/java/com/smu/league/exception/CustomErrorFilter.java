//package com.smu.league.exception;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//import java.net.ConnectException;
//import java.nio.charset.StandardCharsets;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class CustomErrorFilter extends AbstractGatewayFilterFactory<CustomErrorFilter.Config> {
//
//    private final ObjectMapper objectMapper;
//
//    public CustomErrorFilter( ObjectMapper objectMapper ) {
//        super(Config.class);
//        this.objectMapper = objectMapper;
//    }
//
//    @Override
//    public
//    GatewayFilter apply( Config config) {
//        return (exchange, chain) -> chain.filter(exchange)
//                .onErrorResume(throwable -> {
//                    if (throwable instanceof ConnectException) {
//                        log.warn("Connection refused to a microservice: {}" , throwable.getMessage());
//                        return handleConnectionRefused(exchange);
//                    }
//                    return Mono.error(throwable);
//                });
//    }
//
//    private Mono<Void> handleConnectionRefused(ServerWebExchange exchange) {
//        ErrorResponse errorResponse = new ErrorResponse(
//                HttpStatus.SERVICE_UNAVAILABLE.value() + "",
//                "Service temporarily unavailable. Please try again later.",
//                ""
//        );
//
//        byte[] bytes;
//        try {
//            bytes = objectMapper.writeValueAsBytes(errorResponse);
//        } catch (JsonProcessingException e) {
//            log.error("JSON serialization error", e);
//            bytes = ("{\"code\":\"503\",\"message\":\"Server error\"}")
//                    .getBytes(StandardCharsets.UTF_8);
//        }
//
//        exchange.getResponse().setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
//        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
//
//        return exchange.getResponse()
//                .writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
//    }
//
//    public static class Config {
//        // Config customisable à venir si besoin
//    }
//}
