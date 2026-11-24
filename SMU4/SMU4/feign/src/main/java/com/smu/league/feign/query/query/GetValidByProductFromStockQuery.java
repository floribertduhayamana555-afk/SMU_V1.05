package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetValidByProductFromStockQuery(
        String productCode,
        String villageCode,
        String status,
        double qty
) implements Serializable {
}
