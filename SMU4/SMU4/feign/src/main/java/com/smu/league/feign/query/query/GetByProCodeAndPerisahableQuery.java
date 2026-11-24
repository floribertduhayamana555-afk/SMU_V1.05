package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByProCodeAndPerisahableQuery(
        String productCode,
        String perishableType
) implements Serializable {
}
