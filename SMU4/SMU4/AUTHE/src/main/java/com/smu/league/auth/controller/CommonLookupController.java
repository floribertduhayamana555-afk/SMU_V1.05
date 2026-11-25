package com.smu.league.auth.controller;

import com.smu.league.com1.common.controller.dto.LookupCommonCountryResponse;
import com.smu.league.com1.common.controller.dto.LookupCommonResponse;
import com.smu.league.com1.common.controller.handler.Common1QueryHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/user/common/lookup-common/")
@Tag(name = "Common", description = "Data rest API for unite resource")
public class CommonLookupController {
    private final Common1QueryHandler common1QueryHandler;

    @Operation(summary = "Get citizen types")
    @GetMapping(path = "get-citizen-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> citizenTypes() {
        return ResponseEntity.ok(common1QueryHandler.getCitizenTypes());
    }

    @Operation(summary = "Get civil state")
    @GetMapping(path = "get-civil-state", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> civilState() {
        return ResponseEntity.ok(common1QueryHandler.getCivilState());
    }

    @Operation(summary = "Get committee types")
    @GetMapping(path = "get-committee-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> committeeTypes() {
        return ResponseEntity.ok(common1QueryHandler.getCommiteeTypes());
    }

    @Operation(summary = "Get gender")
    @GetMapping(path = "get-gender", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> gender() {
        return ResponseEntity.ok(common1QueryHandler.getGender());
    }


    @Operation(summary = "Get staff types")
    @GetMapping(path = "get-staff-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> staffTypes() {
        return ResponseEntity.ok(common1QueryHandler.getStafTypes());
    }

    @Operation(summary = "Get status")
    @GetMapping(path = "get-status", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> status() {
        return ResponseEntity.ok(common1QueryHandler.getStatus());
    }

    @Operation(summary = "Get village categories")
    @GetMapping(path = "get-village-categories", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> villageCategories() {
        return ResponseEntity.ok(common1QueryHandler.getVillageCategories());
    }

    @Operation(summary = "Get countries ")
    @GetMapping(path = "get-countries", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonCountryResponse> villageCountries() {
        return ResponseEntity.ok(common1QueryHandler.getCountries());
    }


    @Operation(summary = "Get months ")
    @GetMapping(path = "get-months", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LookupCommonResponse> months() {
        return ResponseEntity.ok(common1QueryHandler.getMonths());
    }

}
