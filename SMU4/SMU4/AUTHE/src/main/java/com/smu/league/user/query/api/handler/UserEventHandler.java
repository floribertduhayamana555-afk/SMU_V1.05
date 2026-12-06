package com.smu.league.user.query.api.handler;
import com.smu.league.user.cmd.api.command.*;
import com.smu.league.user.core.model.User;
import reactor.core.publisher.Mono;

public interface UserEventHandler {
    Mono<User> createSuperAdmin(SuperUserItCreatedCommand command);

    Mono<User> update(UserUpdatedCommand command);

    Mono<User> updateImage(UserImageUpdatedCommand command);

    Mono<User> enable(UserChangeStatusCommand command);

    Mono<User> disable(UserChangeStatusCommand command);

    Mono<User> disableGeo(UserChangeStatusCommand command);

    Mono<User> changePharma(UserUpdatedPharmaCommand command);

    Mono<User> enableGeo(UserChangeStatusCommand command);

    Mono<User> updatePassword(UpdatePasswordCommand command);

    Mono<User> resetPassword(ResetPasswordCommand command);

    Mono<Void> resetUserRoles(String code);

    Mono<User> changeRole(UserChangedRoleCommand command);

    Mono<User> create(UserCreatedSecondCommand command);
}