package com.smu.league.settings.stock.query.api.dto;

import java.io.Serializable;

public record LookupCheckStockResponse(
        boolean success,
        boolean available
) implements Serializable {}