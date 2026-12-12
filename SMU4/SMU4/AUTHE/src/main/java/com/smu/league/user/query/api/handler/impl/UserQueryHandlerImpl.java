package com.smu.league.user.query.api.handler.impl;

import com.smu.league.feign.exception.ExceptionResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.core.model.User;
import com.smu.league.user.query.api.handler.UserQueryHandler;
import com.smu.league.user.query.api.repository.UserRepository;
import com.smu.league.user.query.api.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.MalformedURLException;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class UserQueryHandlerImpl implements UserQueryHandler {
    private final UserRepository UserRepository;

    @Override
    public Flux<UserResponse> findAllUser() {
        return UserRepository.findAll().flatMap(this::getUser)
//                .skip(1)
                ;
    }

    @Override
    public Mono<UserResponse> findUserByCode(GetByCodeQuery query) {
        return UserRepository.findUserByUserCode(query.code()).flatMap(this::getUser);
    }


    @Override
    public Mono<UserResponse> findUserByCountryCode(GetByCodeQuery query) {
        return UserRepository.findByCountryCode(query.code()).flatMap(this::getUser);
    }

    @Override
    public Mono<UserResponse> findUserByVillageCode(GetByCodeQuery query) {
        return UserRepository.findByPharmaCode(query.code()).flatMap(this::getUser);
    }

    @Override
    public Mono<UserResponse> findByUsername(String username) {
        return UserRepository.findByUsername(username).flatMap(this::getUser);
    }

    @Override
    public Mono<UrlResource> getUserImageByUserCode(String code) {
        return UserRepository.findUserByUserCode(code).flatMap(im -> {
            Path filePath = Path.of(im.getImage());
            try {
                return Mono.just(new UrlResource(filePath.toUri()));
            } catch (MalformedURLException e) {
                return Mono.error(new ExceptionResponse(MSGRESP.MALFORMED_URL));
            }
        });
    }


    private Mono<UserResponse> getUser(User user) {
        return Mono.just(new UserResponse(user.getUserId(), user.getUserCode(), user.getUsername(), user.getFullname(), user.getPhoneNo(), user.getEmail(), user.getCountryCode(), user.getCountryName(), user.getProvince(),
                user.getCommune(), user.getZone(), user.getQuarter(), user.getAddressName(),
                user.getPharmaName(), user.getPharmaCode(), user.getRoleCode(), user.getRoleName(), user.getStatus(), user.getImage(), user.getLogCreatedDate(), user.getLogCreatedAt(), user.getLogCreatedMonth(), user.getLogCreatedYear(), user.getLogUpdatedDate()));
    }


}
