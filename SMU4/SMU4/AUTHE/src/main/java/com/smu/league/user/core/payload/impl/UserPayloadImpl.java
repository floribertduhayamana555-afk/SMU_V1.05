package com.smu.league.user.core.payload.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smu.league.feign.common.CODE;
//import com.smu.league.feign.core.dto.FieldsValidatorResponse;

import com.smu.league.feign.core.dto.FieldsValidatorResponse;
import com.smu.league.feign.core.dto.MessageResponse;

import com.smu.league.feign.exception.RemoteApiException;
import com.smu.league.feign.exception.response.UsernameException;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.cmd.api.command.UserUpdatedCommand;
import com.smu.league.user.core.model.User;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserPayloadImpl implements UserPayload {
	private final UserRepository userRepository;
	private final ObjectMapper objectMapper;
	private final PasswordEncoder passwordEncoder;
	
	WebClient webClientGlobal;
	
	@jakarta.annotation.PostConstruct
	public void init() throws UnknownHostException {
		String hostIp = InetAddress.getLocalHost().getHostAddress();
		this.webClientGlobal = WebClient.builder().baseUrl("http://" + hostIp + ":6002").build();
	}
	@Override
	public Mono<Boolean> createException(String username) {
		return userRepository.existsByUsername(username);
	}


	@Override
	public Mono<String> getCode() {
		return userRepository.count().flatMap(count -> {
			if (count == 0) {
				return Mono.just("U1R1000000000");
			}
			return userRepository.findByUserCodeDesc().next()
					.map(last -> CODE.generateUserCode(last.getUserCode()))
					.flatMap(generatedCode -> checkAndGenerateUniqueCode(generatedCode))
					.defaultIfEmpty("U1R1000000000");
		});
	}

	private Mono<String> checkAndGenerateUniqueCode(String code) {
		return userRepository.findUserByUserCode(code)
				.hasElement()
				.flatMap(exists -> {
					if (exists) {
						String nextCode = CODE.generateUserCode(code);
						return checkAndGenerateUniqueCode(nextCode);
					}
					return Mono.just(code);
				});
	}


	@Override
	public Mono<Boolean> verifyMobileNo(String phone) {
		return userRepository.existsByPhoneNo(phone);
	}

	@Override
	public Mono<Boolean> verifyEmail(String email) {
		return userRepository.existsByEmail(email);
	}


//	@Override
//	public Mono<Boolean> verifyExistenceOfUserAtLeastOne() {
//		return userRepository.countByStatus("111").map(count -> count == 0);
//	}


	@Override
	public Mono<MessageResponse> verifyPassword(String newPassword, String verifyPassword) {
		if (!Objects.equals(newPassword, verifyPassword)) {
			return Mono.just(new MessageResponse(false, MSGRESP.VERIFY_PASSWORD));
		} else {
			return Mono.just(new MessageResponse(true, "OK"));
		}
	}

	@Override
	public Mono<MessageResponse> verifyOldPassword(String accountCode, String oldPassword) {
		return userRepository.findByUserCode(accountCode).flatMap(user -> {
			if (user == null) {
				return Mono.just(new MessageResponse(false, "User not found"));
			} else if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
				return Mono.just(new MessageResponse(false, "Mot de passe incorrect"));
			} else {
				return Mono.just(new MessageResponse(true, "OK"));
			}
		});
	}

	@Override
	public Mono<Boolean> memberVillageException(String userCode, String villageCode) {
		return userRepository.existsByUserCodeAndPharmaCode(userCode, villageCode);
	}


	@Override
	public Mono<MessageResponse> updateException(UserUpdatedCommand request) {
		log.info("updateException called for userCode: {}", request.userCode());
		return userRepository.findByUserCode(request.userCode())
				.switchIfEmpty(Mono.error(new UsernameException("User not found")))
				.flatMap(user -> {
					log.info("User found: {}", user.getUserCode());
					Mono<User> phoneCheck = userRepository.findByPhoneNo(request.mobileNo())
							.flatMap(phoneUser -> {
								if (!user.getUserCode().equals(phoneUser.getUserCode())) {return Mono.error(new UsernameException(MSGRESP.MOBILE_EXIST));}
								return Mono.just(user);
							})
							.switchIfEmpty(Mono.just(user));
					Mono<User> emailCheck = userRepository.findByEmail(request.email()).flatMap(emailUser -> {
								if (!user.getUserCode().equals(emailUser.getUserCode())) {return Mono.error(new UsernameException(MSGRESP.EMAIL_EXIST));}
								return Mono.just(user);
							})
							.switchIfEmpty(Mono.just(user));
					return Mono.zip(phoneCheck, emailCheck)
							.flatMap(tuple -> {
								log.info("Phone and email checks passed");
								return userRepository.save(tuple.getT1()) // ou update
										.map(updatedUser -> new MessageResponse(true, MSGRESP.OK));
							})
							.onErrorResume(e -> {
								log.error("Error in updateException: {}", e.getMessage(), e);
								return Mono.error(e);
							});
				})
				.onErrorResume(e -> {
					log.error("Error finding user: {}", e.getMessage(), e);
					return Mono.error(e);
				});
	}


@Override
public Mono<? extends Throwable> handleError(ClientResponse response) {
	HttpStatus status = (HttpStatus) response.statusCode ( );

	return response.bodyToMono ( JsonNode.class ).flatMap ( root -> {

		if ( root.has ( "fieldsValidator" ) ) {
			FieldsValidatorResponse validation = objectMapper.convertValue ( root, FieldsValidatorResponse.class );
			return Mono.error ( new RemoteApiException( status, validation ) );
		}
		if ( root.has ( "message" ) ) {
			return Mono.error ( new RemoteApiException ( status, root.get ( "message" ).asText ( ) ) );
		}
		return Mono.error ( new RemoteApiException( status, "Erreur du service distant !!" ) );
	} );
}


}

