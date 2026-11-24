package com.smu.league.role.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.role.cmd.api.command.RoleCreatedCommand;
import com.smu.league.role.core.exception.RoleNameExceptionResponse;
import com.smu.league.role.core.payload.RolePayload;
import com.smu.league.role.query.api.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RolePayloadImpl implements RolePayload {
    private final RoleRepository roleRepository;
    Logger logger = Logger.getLogger(getClass().getName());


    @Override
    public Mono<String> getCode() {
        return roleRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("R1E1000000000");
            }
            return roleRepository.findByRoleCodeDesc().next().map(last -> Code.generateRoleCode(last.getRoleCode())).defaultIfEmpty("R1E1000000000");
        });
    }


    @Override
    public Mono<MessageResponse> regexpRoleId(String roleId) {
        String regexpRoleId = "^[a-z0-9-]{36}$";
        Pattern patternRoleId = Pattern.compile(regexpRoleId);
        Matcher matcherRoleId = patternRoleId.matcher(roleId);
        if (!matcherRoleId.matches()) return Mono.just(new MessageResponse(false, MSGRESP.ID_REGEX));
        return Mono.just(new MessageResponse(true, "OK"));
    }

    @Override
    public Mono<MessageResponse> createException(RoleCreatedCommand request) {
        if (request.roleName() == null)
            return Mono.just(new MessageResponse(false, "Vous devez ramplir tous les champs"));
        return roleRepository.existsRoleByRoleName(request.roleName()).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) {
                return Mono.error(new RoleNameExceptionResponse("Le nom du rôle existe déjà"));
            }
            return Mono.just(new MessageResponse(true, "OK"));
        });

    }


    @Override
    public Mono<String> listToString(List<String> permissions) {
        return Mono.just(String.join("__", permissions));
    }

    @Override
    public List<String> stringToList(String permissions) {
        return List.of(permissions.split("__"));
    }
}
