package com.smu.league.feign.query.query;

import java.io.Serializable;

public record GetByShelfAndPharmaQuery(
        String shelfCode,
        String pharmaCode
) implements Serializable {
}
