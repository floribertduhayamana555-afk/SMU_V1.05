package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByShelfAndPharmaAndLotQuery(
        String shelfCode,
        String pharmaCode,
        String lot
) implements Serializable {
}
