package com.smu.league.auth.reponse.ui;

import com.smu.league.auth.reponse.AuthResponse;
import com.smu.league.auth.reponse.AuthUserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "JWT Auth response")
public record JWTAuthResponse(
        boolean success, AuthResponse auth,
        AuthUserResponse userAuth) implements Serializable {}
