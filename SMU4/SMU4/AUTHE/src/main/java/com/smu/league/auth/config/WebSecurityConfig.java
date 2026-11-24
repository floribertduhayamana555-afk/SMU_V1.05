package com.smu.league.auth.config;

import com.smu.league.auth.filter.AuthoritiesLoggingAfterFilter;
import com.smu.league.auth.filter.JwtAccessDeniedHandler;
import com.smu.league.auth.filter.JwtAuthenticationEntryPoint;
import com.smu.league.auth.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class WebSecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final AuthoritiesLoggingAfterFilter authoritiesLoggingAfterFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    public WebSecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, AuthoritiesLoggingAfterFilter authoritiesLoggingAfterFilter, JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint, JwtAccessDeniedHandler accessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authoritiesLoggingAfterFilter = authoritiesLoggingAfterFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public ReactiveAuthenticationManager reactiveAuthenticationManager(ReactiveUserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        UserDetailsRepositoryReactiveAuthenticationManager authManager = new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        authManager.setPasswordEncoder(passwordEncoder);
        return authManager;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http.httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance()).addFilterAt(jwtAuthenticationFilter,
                        SecurityWebFiltersOrder.AUTHENTICATION).addFilterAfter(authoritiesLoggingAfterFilter,
                        SecurityWebFiltersOrder.AUTHORIZATION).authorizeExchange(request -> request
                        .pathMatchers(
                                "api/v1/smu/league/auth/web-sign-in",
                                "api/v1/smu/league/auth/user/lookup-user/verify-user-status",
                                "api/v1/smu/league/auth/user/common/lookup-common/**",
                                "api/v1/smu/league/auth/logout",
                                "api/v1/smu/league/auth/user/create-super-admin",
                                "api/v1/smu/league/global/expense/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-resources/**",
                                "/swagger-ui.html",
                                "/webjars/**").permitAll()
                        .pathMatchers("api/v1/smu/league/**").authenticated()
                        .pathMatchers("/**").denyAll())
                .build();
    }
}
