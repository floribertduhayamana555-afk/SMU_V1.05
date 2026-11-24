package com.smu.league.feign.cmd;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;


@Schema(name = "CreateRawStockCommand")
public record CreateRawStockCommand(
        String userCode,
        String userName,
        String rawMaterialCode,
        String rawMaterialName,
        String perishableType,
        String expiration,
        double input,
        String villageCode,
        String villageName,
        double amount,
        String recordDate
) implements Serializable {}
