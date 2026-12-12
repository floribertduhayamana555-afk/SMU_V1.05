package com.smu.league.settings.stockDet.query.api.dto;

import java.io.Serializable;

public record LookupCheckStockResponse(
        boolean success,
        boolean available
) implements Serializable {}