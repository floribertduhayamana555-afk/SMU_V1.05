package com.smu.league.auth.reponse;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "Auth user response")
public record AuthUserResponse(
        String fullName, String username, String userCode,
        String pharmaCode,String pharmaName,

        String countryCode, String countryName,
        List<String> role, List<String> permissions) implements Serializable {}
