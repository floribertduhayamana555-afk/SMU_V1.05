package com.smu.league.user.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.user.query.api.response.UserResponse;
import org.springframework.core.io.UrlResource;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserQueryHandler {
    Flux<UserResponse> findAllUser();

    Mono<UserResponse> findUserByCode(GetByCodeQuery query);

    Mono<UserResponse> findUserByCountryCode(GetByCodeQuery query);

    Mono<UserResponse> findUserByVillageCode(GetByCodeQuery query);

    Mono<UserResponse> findByUsername(String username);

    Mono<UrlResource> getUserImageByUserCode(String code);
}
