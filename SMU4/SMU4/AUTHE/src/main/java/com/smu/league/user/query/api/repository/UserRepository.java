package com.smu.league.user.query.api.repository;

import com.smu.league.user.core.model.User;
import org.springframework.data.r2dbc.repository.Query;              // ✅ R2DBC
import org.springframework.data.r2dbc.repository.R2dbcRepository;     // ✅ R2DBC
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends R2dbcRepository<User, String> {
    Mono<User> findUserByUserCode(@Param("code") String code);
    Mono<Boolean> existsByUsername(@Param("username") String username);
    Mono<User> findByUsername(@Param("username") String username);
    Mono<User> findByUserCode( String userCode);
    Mono<Long> countByStatus(String status);


    @Query("SELECT * FROM users ORDER BY user_code DESC")
    Flux<User> findByUserCodeDesc();

    Mono<Boolean> existsByUserCodeAndPharmaCode(@Param("user") String user,@Param("code") String code);
    Mono<User> findByPharmaCode(@Param("code") String code);
    Mono<User> findByCountryCode(@Param("code") String code);
    Mono<Boolean> existsByPhoneNo(@Param("phone") String phone);
    Mono<Boolean> existsByEmail(@Param("email") String email);
    Mono<User> findByPhoneNo(@Param("phone") String phone);
    Mono<User> findByEmail(@Param("email") String email);
}
