package com.smu.league.role.core.payload;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.role.cmd.api.command.RoleCreatedCommand;
import com.smu.league.role.cmd.api.command.RoleUpdatedCommand;
import reactor.core.publisher.Mono;

import java.util.List;

public interface RolePayload {
//    Mono<String> getCode(String prefix);

//    Mono<MessageResponse> verifyingRoleId();

    Mono<String> getCode();

    Mono<MessageResponse> regexpRoleId(String roleId);

    Mono<MessageResponse> createException(RoleCreatedCommand request);

//    Mono<MessageResponse> updateException(RoleUpdatedCommand request);

    Mono<String> listToString(List<String> permissions);

    List<String> stringToList(String permissions);
}
