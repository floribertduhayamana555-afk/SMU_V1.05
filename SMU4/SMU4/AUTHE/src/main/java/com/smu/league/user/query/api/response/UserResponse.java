package com.smu.league.user.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "User response")
public record UserResponse(
        String userId,
        String userCode,
        String username,
        String fullname,
        String phoneNo,
        String email,
        String countryCode,
        String countryName,
        String province,
        String commune,
        String zone,
        String quarter,
        String addressName,
        String pharmaName,
        String pharmaCode,
        String roleCode,
        String roleName,
        String status,
        String image,
        String logCreatedDate,
        String logCreatedAt,
        String logCreatedMonth,
        String logCreatedYear,
        String logUpdatedDate
) implements Serializable {
}