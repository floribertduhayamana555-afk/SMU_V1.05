package com.smu.league.user.query.api.handler.impl;

import com.smu.league.user.core.model.Logfailed;
import com.smu.league.user.query.api.handler.LogfailedQueryHandler;
import com.smu.league.user.query.api.repository.LogfailedRepository;
import com.smu.league.user.query.api.response.LogfailedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogfailedQueryHandlerImpl implements LogfailedQueryHandler {

    private final LogfailedRepository logfailedRepository;

    @Override
    public Flux<LogfailedResponse> getAllLogfailed() {
        return logfailedRepository.findAll().map(this::toResponse);
    }

    @Override
    public Flux<LogfailedResponse> getLogfailedByUsername(String username) {
        return logfailedRepository.findByUsernameOrderByLogCreatedAtDesc(username).map(this::toResponse);
    }

    @Override
    public Flux<LogfailedResponse> getLogfailedByIpAddress(String ipAddress) {
        return logfailedRepository.findByIpAddress(ipAddress).map(this::toResponse);
    }

    @Override
    public Mono<LogfailedResponse> getLogfailedById(String id) {
        return logfailedRepository.findById(id).map(this::toResponse);
    }

    @Override
    public Mono<Long> countByUsername(String username) {
        return logfailedRepository.countByUsername(username);
    }

    @Override
    public Mono<Long> countByIpAddress(String ipAddress) {
        return logfailedRepository.countByIpAddress(ipAddress);
    }

    private LogfailedResponse toResponse(Logfailed logfailed) {
        return new LogfailedResponse(
                logfailed.getLogfailed(),
                logfailed.getLogfailedCode(),
                logfailed.getUsername(),
                logfailed.getIpAddress(),
                logfailed.getUserAgent(),
                logfailed.getDeviceType(),
                logfailed.getOperatingSystem(),
                logfailed.getBrowser(),
                logfailed.getCountry(),
                logfailed.getCity(),
                logfailed.getFailureReason(),
                logfailed.getLogCreatedDate(),
                logfailed.getLogCreatedAt(),
                logfailed.getLogCreatedMonth(),
                logfailed.getLogCreatedYear(),
                logfailed.getLogUpdatedDate()
        );
    }
}
