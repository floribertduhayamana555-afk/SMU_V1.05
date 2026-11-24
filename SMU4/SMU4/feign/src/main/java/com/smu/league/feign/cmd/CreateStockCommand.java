package com.smu.league.feign.cmd;
import java.io.Serializable;

public record CreateStockCommand(
        String productCode,
        String productName,
        double qty,
        double price,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String expiration


) implements Serializable {}
