package com.smu.league.obr.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Obr response")
public record ObrResponse(
        String obrId,
        String obrCode,
        String collectorFullname,
        String amount,
        String accountObr,
        String period,
        String nif,
        String owner,
        String status,
        String userFullname,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
