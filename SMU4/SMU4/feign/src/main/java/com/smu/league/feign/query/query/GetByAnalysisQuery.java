package com.smu.league.feign.query.query;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
@Schema(name = "GetByAnalysisQuery")
public record GetByAnalysisQuery(
        String status,
        String username,
        String pharmacyCode,
        String start,
        String end
) implements Serializable {
}
