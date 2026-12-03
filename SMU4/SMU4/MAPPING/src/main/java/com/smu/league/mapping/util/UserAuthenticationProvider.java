package com.smu.league.mapping.util;//package bi.gov.otraco.global.account.auth.util;
//
//import com.smu.league.common.handler.CommonQueryHandler;
//import com.smu.league.core.common.Status;
//import com.smu.league.core.exception.response.DeactivateException;
//import com.smu.league.feign.exception.response.PasswordException;
//import com.smu.league.feign.exception.response.UsernameException;
//import com.smu.league.core.utils.AccountMSGRESP;
//import com.smu.league.user.query.api.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.authentication.ReactiveAuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Mono;
//
//@Component
//@RequiredArgsConstructor
//public class UserAuthenticationProvider implements ReactiveAuthenticationManager {
//    private final PasswordEncoder passwordEncoder;
//    private final UserRepository userRepository;
//    private final CommonQueryHandler commonQueryHandler;
//
//    @Override
//    public Mono<Authentication> authenticate(Authentication authentication) throws AuthenticationException {
//        String username = authentication.getName();
////        if (authentication.getCredentials() == null) {
////            return Mono.error(new PasswordException("Password can not be null when the authentication mechanism is unspecified"));
////        }
//        String password = authentication.getCredentials().toString();
//        return userRepository.findByUsername(username)
//                .switchIfEmpty(Mono.error(new UsernameException(AccountMSGRESP.USERNAME_EXCEPTION)))
//                .flatMap(user -> {
//                    if (passwordEncoder.matches(password, user.getPassword())) {
//                        if (user.getUserStatus().equals(Status.DISABLE)) {
//                            return Mono.error(new DeactivateException(AccountMSGRESP.USER_DISABLE));
//                        }
//
//                        return commonQueryHandler.getPermission(user).flatMap(permissions -> {
//                            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
//                                    username, password, GrantedAuthorities.get(permissions));
//                            token.setDetails(authentication.getDetails());
//                            return Mono.just(token);
//                        });
//                    } else {
//                        return Mono.error(new PasswordException(AccountMSGRESP.PASSWORD_EXCEPTION));
//                    }
//                });
//    }
//}
