package com.smu.league.role.query.api.repository;

import com.smu.league.role.core.model.Role;
import org.springframework.data.r2dbc.repository.Query;              // ✅ R2DBC
import org.springframework.data.r2dbc.repository.R2dbcRepository;     // ✅ R2DBC
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface RoleRepository extends R2dbcRepository<Role, String> {

    Mono<Boolean> existsRoleByRoleName(@Param("roleName") String roleName);

    Mono<Role> findByRoleCode(@Param("roleCode") String roleCode);

    // ✅ Tri décroissant en SQL natif PostgreSQL
    @Query("SELECT * FROM roles ORDER BY role_code DESC")
    Flux<Role> findByRoleCodeDesc();
}