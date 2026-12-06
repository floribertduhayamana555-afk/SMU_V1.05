package com.smu.league.feign.query.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Pharmacy response")
public record PharmacyResponse(
        String pharmacyId,
        String pharmacyCode,
        String pharmacyName,
        String nickname,
        String ownerCode,
        String ownerFullname,
        String province,
        String commune,
        String zone,
        String quarter,
        String longitude,
        String latitude,
        String rayon,
        String addressName,
        String routeNo,
        String houseNo,
        String phoneNo,
        String nif,
        String rc,
        String status,
        String logCreatedAt,
        String logCreatedMonth,
        String logCreatedYear,
        String logCreatedDate
) implements Serializable {}
