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
import com.smu.league.user.core.model.Logfailed;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.repository.LogfailedRepository;
import com.smu.league.user.query.api.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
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
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;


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
    private final LogfailedRepository logfailedRepository;
    private final R2dbcEntityTemplate template;

    @Operation(summary = "Sign in or login user REST API")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)


    public Mono<ResponseEntity<?>> authenticateWebUser(@Valid @RequestBody LoginSignInCommand signInRequest, ServerWebExchange exchange) {


        Authentication authToken = new UsernamePasswordAuthenticationToken(signInRequest.username(), signInRequest.password());
        var jwtAuthResponse = authenticationManager.authenticate(authToken).flatMap(auth -> userRepository.findByUsername(auth.getName()).flatMap(user -> {
            String token = tokenProvider.generateToken(auth);

            return userAccountPayload.memberVillageException(user.getUserCode(), user.getCountryCode()).flatMap(exists -> {
                if (Boolean.TRUE.equals(exists)) {
                    return saveFailedLoginAttempt(signInRequest.username(), exchange, MSGRESP.FAILED)
                            .thenReturn(ResponseEntity.badRequest().body(new JWTAuthResponse(false, new AuthResponse(MSGRESP.FAILED), null)));
                }
                return saveFailedLoginAttempt(signInRequest.username(), exchange, MSGRESP.USER_DISABLE)
                        .thenReturn(ResponseEntity.badRequest().body(new JWTAuthResponse(false, new AuthResponse(MSGRESP.USER_DISABLE), null)));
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
            return saveFailedLoginAttempt(signInRequest.username(), exchange, message)
                    .thenReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON).body(new JWTAuthResponse(false, new AuthResponse(message), null)));
        });
        return jwtAuthResponse.map(jwtAuthResponseResponseEntity -> {
            if (Objects.requireNonNull(jwtAuthResponseResponseEntity.getBody()).success()) {
                return ResponseEntity.ok(jwtAuthResponseResponseEntity.getBody());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse(false, jwtAuthResponseResponseEntity.getBody().auth().accessToken()));
            }
        });
    }

    private Mono<Void> saveFailedLoginAttempt(String username, ServerWebExchange exchange, String failureReason) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String ipAddress = exchange.getRequest().getRemoteAddress() != null 
                ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() 
                : "unknown";
        String userAgent = exchange.getRequest().getHeaders().getFirst("User-Agent");

        Logfailed logfailed = Logfailed.builder()
                .logfailed(UUID.randomUUID().toString())
                .logfailedCode("LOG-" + System.currentTimeMillis())
                .username(username)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .deviceType(extractDeviceType(userAgent))
                .operatingSystem(extractOperatingSystem(userAgent))
                .browser(extractBrowser(userAgent))
                .country(extractCountry(ipAddress))
                .city(extractCity(ipAddress))
                .failureReason(failureReason)
                .logCreatedDate(now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .logCreatedAt(now.format(formatter))
                .logCreatedMonth(now.format(DateTimeFormatter.ofPattern("MM")))
                .logCreatedYear(now.format(DateTimeFormatter.ofPattern("yyyy")))
                .logUpdatedDate(now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .build();

        return template.insert(logfailed).then();
    }

    private String extractDeviceType(String userAgent) {
        if (userAgent == null) return "unknown";
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            return "mobile";
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            return "tablet";
        }
        return "desktop";
    }

    private String extractOperatingSystem(String userAgent) {
        if (userAgent == null) return "unknown";
        String ua = userAgent.toLowerCase();
        if (ua.contains("windows")) return "Windows";
        if (ua.contains("mac os") || ua.contains("macintosh")) return "MacOS";
        if (ua.contains("linux")) return "Linux";
        if (ua.contains("android")) return "Android";
        if (ua.contains("iphone") || ua.contains("ipad")) return "iOS";
        return "unknown";
    }

    private String extractBrowser(String userAgent) {
        if (userAgent == null) return "unknown";
        String ua = userAgent.toLowerCase();
        if (ua.contains("chrome") && !ua.contains("edg")) return "Chrome";
        if (ua.contains("firefox")) return "Firefox";
        if (ua.contains("safari") && !ua.contains("chrome")) return "Safari";
        if (ua.contains("edg") || ua.contains("edge")) return "Edge";
        if (ua.contains("opera")) return "Opera";
        return "unknown";
    }

    private String extractCountry(String ipAddress) {
        return "unknown";
    }

    private String extractCity(String ipAddress) {
        return "unknown";
    }
}
