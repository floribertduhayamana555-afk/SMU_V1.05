package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByProCodeAndPerisahableAndPharmaAndExpirationQuery(
        String pharmaCode,
        String drugCode,
        String expiration
) implements Serializable {
}
