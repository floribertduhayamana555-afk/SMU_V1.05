package com.smu.league.common.handler.impl;

import com.smu.league.common.handler.CommonQueryHandler;
import com.smu.league.role.core.model.Role;
import com.smu.league.role.core.payload.RolePayload;
import com.smu.league.role.query.api.repository.RoleRepository;
import com.smu.league.user.core.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CommonQueryHandlerImpl implements CommonQueryHandler {
private final RoleRepository roleRepository;
private final RolePayload rolePayload;


@Override
public Mono<List<String>> getPermission (User user) {
	List<String> userRoles = rolePayload.stringToList ( user.getRoleCode ( ) );
	
	return Flux.fromIterable ( userRoles ).flatMap ( roleCode -> switch (roleCode) {
		case "TOUT:ADMIN", "DEFAULT:ROLE" -> Mono.just ( List.of ( roleCode ) );
		default ->
				roleRepository.findByRoleCode ( roleCode ).map ( role -> rolePayload.stringToList ( role.getPermissions ( ) ) ).defaultIfEmpty ( Collections.emptyList ( ) );
	} ).flatMapIterable ( list -> list ).distinct ( ).collectList ( );
}

@Override
public Mono<List<String>> getRoleNames (User user) {
	List<String> userRoles = rolePayload.stringToList ( user.getRoleCode ( ) );
	return Flux.fromIterable ( userRoles ).flatMap ( roleCode -> switch (roleCode) {
		case "TOUT:ADMIN" -> Mono.just ( "ADMIN" );
		
		case "DEFAULT:ROLE" -> Mono.just ( "DEFAULT ROLE" );
		default -> roleRepository.findByRoleCode ( roleCode ).map ( Role::getRoleName )
				           
				           .defaultIfEmpty ( "DEFAULT ROLE" );
	} ).distinct ( ).collectList ( );
}
}
