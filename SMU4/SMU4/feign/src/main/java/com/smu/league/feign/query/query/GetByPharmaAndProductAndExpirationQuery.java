package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByPharmaAndProductAndExpirationQuery(
        String villageCode,
        String productCode,
        String expiration
) implements Serializable {
}
