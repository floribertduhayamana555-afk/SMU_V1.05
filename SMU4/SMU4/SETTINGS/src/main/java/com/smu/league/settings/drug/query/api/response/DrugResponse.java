package com.smu.league.settings.drug.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Drug response")
public record DrugResponse(
        String drugId,
        String drugCode,
        String drugName,
        String shelfCode,
        String shelfName,
        String genericName,
        String grpMedicine,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
