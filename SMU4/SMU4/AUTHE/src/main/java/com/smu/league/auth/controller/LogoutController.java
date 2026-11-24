package com.smu.league.auth.controller;

import com.smu.league.auth.command.LogoutCommand;
import com.smu.league.auth.logout.JwtBlacklistService;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.user.query.api.repository.UserRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/logout")
@Tag(name = "Auth", description = "Auth sign in REST API")
public class LogoutController {
    private final JwtBlacklistService jwtBlacklistService;
    private final UserRepository userRepository;

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> logout(@Valid @RequestBody LogoutCommand command) {
        if (command.token() == null || command.token().isBlank()) {
            return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, "Pas de token fourni")));
        }

        String raw = command.token().trim();
        String token = raw.startsWith("Bearer ") ? raw.substring(7) : raw;

        return jwtBlacklistService.blacklistToken(token)
                .map(saved -> ResponseEntity.ok(
                        new MessageResponse(true, "Logout successful")));
    }
}
