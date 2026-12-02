package com.smu.league.settings.province.query.api.repository;

import com.smu.league.settings.province.core.model.Province;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ProvinceRepository extends R2dbcRepository<Province, String> {

    Mono<Province> findByProvinceId(@Param("provinceId") String provinceId);

    Mono<Boolean> existsByProvinceName(@Param("provinceName") String provinceName);

    Mono<Province> findByProvinceName(@Param("provinceName") String provinceName);

    @Query("SELECT * FROM provinces ORDER BY province_name ASC")
    Flux<Province> findAllOrdered();
}
