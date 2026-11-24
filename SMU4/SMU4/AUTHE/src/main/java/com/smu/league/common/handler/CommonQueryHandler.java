package com.smu.league.common.handler;


import com.smu.league.user.core.model.User;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CommonQueryHandler {
    Mono<List<String>> getPermission(User user);

    Mono<List<String>> getRoleNames(User user);
}