package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByCodeQuery(
        String code
) implements Serializable {
}
