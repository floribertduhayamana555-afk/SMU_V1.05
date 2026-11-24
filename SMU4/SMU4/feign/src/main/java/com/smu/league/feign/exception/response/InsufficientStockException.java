package com.smu.league.feign.exception.response;

import lombok.Getter;

@Getter
public class InsufficientStockException extends RuntimeException {
    private final String drugCode;
    private final double available;
    private final double requested;

    public InsufficientStockException(String message, String drugCode,
                                      double available, double requested) {
        super(message);
        this.drugCode = drugCode;
        this.available = available;
        this.requested = requested;
    }
}