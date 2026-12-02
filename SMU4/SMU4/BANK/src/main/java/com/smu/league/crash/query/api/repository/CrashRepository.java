package com.smu.league.crash.query.api.repository;

import com.smu.league.crash.core.model.Crash;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public interface CrashRepository extends R2dbcRepository<Crash, String> {

    Mono<Boolean> existsByMotif(@Param("motif") String motif);

    Mono<Crash> findByMotif(@Param("motif") String motif);

    Mono<Crash> findByCrashCode(@Param("code") String code);
    Flux<Crash> findByPharmacyCodeAndStatus(@Param("code") String code,@Param("status") String status);
    Mono<Crash> findByPharmacyCode(@Param("code") String code);

    Flux<Crash> findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus
            (@Param("logCreatedAt") String logCreatedAt, @Param("username") String username, @Param("pharmacyCode")
            String pharmacyCode,@Param("status") String status);

    @Query(
            "SELECT * FROM crashes WHERE log_created_date = :logCreatedAt AND username = :username AND pharmacy_code = :pharmacyCode " +
                    "AND status IN (:statuses)")
    Flux<Crash> findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatusIn(
            @Param("logCreatedAt") String logCreatedAt, @Param("username") String username, @Param("pharmacyCode")
            String pharmacyCode, @Param("statuses") List<String> statuses);



    @Query("SELECT * FROM crashes ORDER BY crash_code DESC")
    Flux<Crash> findByCodeDesc();

    @Query("SELECT SUM(amount) FROM crashes WHERE status = :status")
    Mono<Double> sumAmountByStatus(@Param("status") String status);

    @Query("SELECT SUM(amount) FROM crashes WHERE status = :status AND (:pharmacyCode IS NULL OR pharmacy_code = :pharmacyCode)")
    Mono<Double> sumAmountByStatusWithFilters(
            @Param("status") String status,
            @Param("pharmacyCode") String pharmacyCode);
}
