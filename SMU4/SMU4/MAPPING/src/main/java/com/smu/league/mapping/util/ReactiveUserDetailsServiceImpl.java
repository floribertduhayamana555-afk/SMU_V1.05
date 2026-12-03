package com.smu.league.mapping.util;

import com.smu.league.common.handler.CommonQueryHandler;
import com.smu.league.user.query.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ReactiveUserDetailsServiceImpl implements ReactiveUserDetailsService {
    private final UserRepository userRepository;
    private final CommonQueryHandler commonQueryHandler;

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found")))
                .flatMap(user -> commonQueryHandler.getPermission(user)
                        .map(permissions -> User.builder()
                                .username(user.getUsername())
                                .password(user.getPassword())
                                .authorities(GrantedAuthorities.get(permissions))
                                .build()));
    }
}
