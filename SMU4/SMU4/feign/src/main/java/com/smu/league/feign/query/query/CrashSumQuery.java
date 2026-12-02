package com.smu.league.feign.query.query;

import java.io.Serializable;

public record CrashSumQuery (
    String pharmacyCode,
    String status
)implements Serializable {
}
