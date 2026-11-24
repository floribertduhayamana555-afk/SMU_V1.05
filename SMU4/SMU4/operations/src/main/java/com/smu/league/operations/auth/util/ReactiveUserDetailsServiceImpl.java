package com.smu.league.operations.auth.util;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ReactiveUserDetailsServiceImpl implements ReactiveUserDetailsService {


    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return Mono.just(User.builder().username(username).password("").authorities("ROLE_USER").build());
    }
}
