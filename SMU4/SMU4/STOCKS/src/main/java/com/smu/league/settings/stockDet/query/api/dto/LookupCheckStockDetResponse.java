package com.smu.league.settings.stockDet.query.api.dto;

import java.io.Serializable;

public record LookupCheckStockDetResponse(
        boolean success,
        boolean available
) implements Serializable {}