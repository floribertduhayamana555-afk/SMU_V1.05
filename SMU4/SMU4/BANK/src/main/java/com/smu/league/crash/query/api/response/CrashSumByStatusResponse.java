package com.smu.league.crash.query.api.response;

import java.util.List;

public record CrashSumByStatusResponse(
        double totalAmount,
        String pharmacyCode,
        String pharmacyName,
        String status,
        List<RetraitCombination> possibleWithdrawals
) {
    public record RetraitCombination(
            double montantTotalProbality
    ) {}
}