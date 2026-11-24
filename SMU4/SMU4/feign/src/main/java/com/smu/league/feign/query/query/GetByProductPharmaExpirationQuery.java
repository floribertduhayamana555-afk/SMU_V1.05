package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByProductPharmaExpirationQuery(
        String product,
        String village
) implements Serializable {
}
