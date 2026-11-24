package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByProCodeAndPharmaAndExpirationQuery(
        String productCode, String pharmaCode, String expiration
) implements Serializable {
}
