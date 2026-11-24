package com.smu.league.auth.controller;

import com.smu.league.auth.command.LoginSignInCommand;
import com.smu.league.auth.filter.JwtTokenProvider;
import com.smu.league.auth.reponse.AuthResponse;
import com.smu.league.auth.reponse.AuthUserResponse;
import com.smu.league.auth.reponse.ui.JWTAuthResponse;
import com.smu.league.common.handler.CommonQueryHandler;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.exception.response.DeactivateException;
import com.smu.league.feign.exception.response.PasswordException;

import com.smu.league.feign.exception.response.UsernameException;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Objects;


@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/web-sign-in")
//   api/v1/smu/league/auth/web-sign-in
@Tag(name = "Auth", description = "Auth sign in REST API")
public class LoginController {
    private final JwtTokenProvider tokenProvider;
    private final ReactiveAuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final CommonQueryHandler commonQueryHandler;
    private final UserPayload userAccountPayload;

    @Operation(summary = "Sign in or login user REST API")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)


    public Mono<ResponseEntity<?>> authenticateWebUser(@Valid @RequestBody LoginSignInCommand signInRequest) {


        Authentication authToken = new UsernamePasswordAuthenticationToken(signInRequest.username(), signInRequest.password());
        var jwtAuthResponse = authenticationManager.authenticate(authToken).flatMap(auth -> userRepository.findByUsername(auth.getName()).flatMap(user -> {
            String token = tokenProvider.generateToken(auth);

            return userAccountPayload.memberVillageException(user.getUserCode(), user.getCountryCode()).flatMap(exists -> {
                if (Boolean.TRUE.equals(exists)) {
                    return Mono.just(ResponseEntity.badRequest().body(new JWTAuthResponse(false, new AuthResponse(MSGRESP.FAILED), null)));
                }
                return Mono.just(ResponseEntity.badRequest().body(new JWTAuthResponse(false, new AuthResponse(MSGRESP.USER_DISABLE), null)));
            }).then(Mono.defer(() -> {
                return commonQueryHandler.getPermission(user).flatMap(permissions -> commonQueryHandler.getRoleNames(user).map(roleNames -> {
                    AuthUserResponse authUser = new AuthUserResponse(
                            user.getFullname(), user.getUsername(), user.getUserCode(),
                            user.getPharmaCode(),
                            user.getPharmaName(),
                            user.getCountryCode(), user.getCountryName(),
                            roleNames, permissions);

                    return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(new JWTAuthResponse(true, new AuthResponse(token), authUser));
                }));


            }));
        })).onErrorResume(e -> {
            String message = "Erreur d'authentification";
            if (e instanceof UsernameException || e instanceof PasswordException || e instanceof DeactivateException) {
                message = e.getMessage();
            } else if (e.getMessage() != null) {
                message += ": " + e.getMessage();
            }
            return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON).body(new JWTAuthResponse(false, new AuthResponse(message), null)));
        });
        return jwtAuthResponse.map(jwtAuthResponseResponseEntity -> {
            if (Objects.requireNonNull(jwtAuthResponseResponseEntity.getBody()).success()) {
                return ResponseEntity.ok(jwtAuthResponseResponseEntity.getBody());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse(false, jwtAuthResponseResponseEntity.getBody().auth().accessToken()));
            }
        });
    }
}
