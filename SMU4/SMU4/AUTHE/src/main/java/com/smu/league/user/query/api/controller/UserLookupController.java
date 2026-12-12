package com.smu.league.user.query.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.core.utils.MSGRESP;



import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.dto.AllLookupUserResponse;
import com.smu.league.user.query.api.dto.LookupUserResponse;
import com.smu.league.user.query.api.handler.UserQueryHandler;
import com.smu.league.user.query.api.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@AllArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/user/lookup-user/")
@Tag(name = "User", description = "Data REST API for user resource")
public class UserLookupController {
    private final UserQueryHandler userQueryHandler;
    private  final UserPayload userPayload;
    private final UserRepository userRepository;

    @Operation(summary = "Get all users")
    @GetMapping(path = "get-users", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> getUsers() {
        return userQueryHandler.findAllUser()
                .collectList()
                .map(userResponses ->
                        new AllLookupUserResponse(true, userResponses))
                .map(ResponseEntity::ok);
    }



    @Operation(summary = "Get user by code")
    @PutMapping(path = "get-user-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupUserResponse>> getUserByCode(@Valid @RequestBody GetByCodeQuery query) {
        return userQueryHandler.findUserByCode(query)
                .map(userResponses ->
                        new LookupUserResponse(true, userResponses))
                .map(ResponseEntity::ok);
    }





    @Operation(summary = "Get user by country code")
    @PutMapping(path = "get-user-by-country-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupUserResponse>> getUByCountryCode(@Valid @RequestBody GetByCodeQuery query) {
        return userQueryHandler.findUserByCountryCode(query)
                .map(userResponses ->
                        new LookupUserResponse(true, userResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get user by pharma code")
    @PutMapping(path = "get-user-by-pharma-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupUserResponse>> getUByVillageCode(@Valid @RequestBody GetByCodeQuery query) {
        return userQueryHandler.findUserByVillageCode(query)
                .map(userResponses ->
                        new LookupUserResponse(true, userResponses))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get user by username")
    @GetMapping(path = "get-user-by-username", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupUserResponse>> getUserByUsername(@RequestParam String username) {
        return userQueryHandler.findByUsername(username)
                .map(userResponses ->
                        new LookupUserResponse(true, userResponses))
                .map(ResponseEntity::ok);
    }



    @Operation(summary = "Get image by code")
    @PutMapping(path = "get-user-image-by-user-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> getImageByCodes(@Valid @RequestBody GetByCodeQuery query) {
        return userQueryHandler.getUserImageByUserCode(query.code()).<ResponseEntity<?>>map(urlResource -> ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG).body(urlResource)).onErrorResume(ex -> Mono.just(ResponseEntity.badRequest()
                .body(new MessageResponse(false, ex.getMessage())))).switchIfEmpty(Mono.just(ResponseEntity.badRequest()
                .body(new MessageResponse(false, MSGRESP.CODE_NO_EXIST))));
    }





    @Operation(summary = "Verify user existance")
    @GetMapping(path = "verify-user-existance", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MessageResponse> verifyUser() {
        return userRepository.countByStatus("111")
                .flatMap(count -> {
                    if (count < 1) {
                        return Mono.just(new MessageResponse(true, "N'y a personne"));
                    } else {
                        return Mono.just(new MessageResponse(false, "Etape dépassée"));
                    }
                });
    }
}
