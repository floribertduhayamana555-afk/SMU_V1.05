package com.smu.league.feign.exception.response;

public class StockSellException extends RuntimeException {
    public StockSellException(String message) { super(message); }
}