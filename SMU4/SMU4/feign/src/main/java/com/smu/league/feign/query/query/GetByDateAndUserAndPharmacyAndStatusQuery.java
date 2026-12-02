package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByDateAndUserAndPharmacyAndStatusQuery(
        String dates,
        String username,
        String pharmacy,
        String status
) implements Serializable {
}
