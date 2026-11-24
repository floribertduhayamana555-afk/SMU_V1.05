package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByProFromStockQuery(
        String productCode,
        String villageCode,
        String expiration,
        String perishableType,
        String status,
        double qty
) implements Serializable {
}
