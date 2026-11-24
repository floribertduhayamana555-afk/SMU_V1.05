package com.smu.league.user.core.payload;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.user.cmd.api.command.UserUpdatedCommand;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;

public interface UserPayload {

    Mono<Boolean> createException(String username);

    Mono<String> getCode();

    Mono<Boolean> verifyMobileNo(String phone);

    Mono<Boolean> verifyEmail(String email);


    Mono<MessageResponse> verifyPassword(String newPassword, String verifyPassword);

    Mono<MessageResponse> verifyOldPassword(String accountCode, String oldPassword);

    Mono<Boolean> memberVillageException(String userCode, String villageCode);

    Mono<MessageResponse> updateException(UserUpdatedCommand request);

    Mono<? extends Throwable> handleError(ClientResponse response);
}
