package com.smu.league.settings.province.query.api.controller;

import com.smu.league.settings.province.query.api.dto.AllLookupProvinceResponse;
import com.smu.league.settings.province.query.api.dto.LookupProvinceResponse;
import com.smu.league.settings.province.query.api.handler.ProvinceQueryHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "api/v1/smu/league/settings/province/lookup-province/")
@Tag(name="Mapping", description = "Data REST API for province resource")
@RequiredArgsConstructor
public class ProvinceLookupController {
    private final ProvinceQueryHandler provinceQueryHandler;

    @Operation(summary = "Get all provinces")
    @GetMapping(path = "get-provinces", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupProvinceResponse>> getProvinces() {
        return provinceQueryHandler.findAll()
                .collectList()
                .map(provinceResponses -> new AllLookupProvinceResponse(true, provinceResponses))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get province by id")
    @GetMapping(path = "get-province-by-id/{provinceId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupProvinceResponse>> getProvinceById(@PathVariable String provinceId) {
        return provinceQueryHandler.findById(provinceId)
                .map(provinceResponse -> new LookupProvinceResponse(true, provinceResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Province not found")))
                .map(ResponseEntity::ok);
    }
}
