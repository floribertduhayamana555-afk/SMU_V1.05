package com.smu.league.user.query.api.controller;

import com.smu.league.user.query.api.dto.AllLogfailedResponse;
import com.smu.league.user.query.api.dto.LogfailedLookupResponse;
import com.smu.league.user.query.api.handler.LogfailedQueryHandler;
import com.smu.league.user.query.api.response.LogfailedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Comparator;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/logfailed")
@Tag(name = "Logfailed", description = "Failed Login Attempts Endpoints")
public class LogfailedController {

    private final LogfailedQueryHandler logfailedQueryHandler;

    @Operation(summary = "Display all failed login attempts")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLogfailedResponse>> getAllLogfailed() {
        return logfailedQueryHandler.getAllLogfailed()
                .sort(Comparator.comparing(LogfailedResponse::logCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collectList()
                .map(list -> new AllLogfailedResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get failed login attempt by ID")
    @GetMapping(path = "/get-by-id/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LogfailedLookupResponse>> getLogfailedById(@PathVariable String id) {
        return logfailedQueryHandler.getLogfailedById(id)
                .map(t -> new LogfailedLookupResponse(true, t))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get failed login attempts by username")
    @GetMapping(path = "/get-by-username", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLogfailedResponse>> getLogfailedByUsername(@RequestParam String username) {
        return logfailedQueryHandler.getLogfailedByUsername(username)
                .collectList()
                .map(list -> new AllLogfailedResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get failed login attempts by IP address")
    @GetMapping(path = "/get-by-ip", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLogfailedResponse>> getLogfailedByIpAddress(@RequestParam String ipAddress) {
        return logfailedQueryHandler.getLogfailedByIpAddress(ipAddress)
                .collectList()
                .map(list -> new AllLogfailedResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Count failed login attempts by username")
    @GetMapping(path = "/count-by-username", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Long>> countByUsername(@RequestParam String username) {
        return logfailedQueryHandler.countByUsername(username)
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Count failed login attempts by IP address")
    @GetMapping(path = "/count-by-ip", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Long>> countByIpAddress(@RequestParam String ipAddress) {
        return logfailedQueryHandler.countByIpAddress(ipAddress)
                .map(ResponseEntity::ok);
    }
}
