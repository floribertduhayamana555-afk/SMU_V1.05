package com.smu.league.bankAccountWithdraw.query.api.handler.impl;

import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import com.smu.league.bankAccountWithdraw.query.api.handler.BankAccountWithdrawQueryHandler;
import com.smu.league.bankAccountWithdraw.query.api.repository.BankAccountWithdrawRepository;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawAnalyseResponse;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class BankAccountWithdrawQueryHandlerImpl implements BankAccountWithdrawQueryHandler {
    private final BankAccountWithdrawRepository bankAccountWithdrawRepository;

    @Override
    public Flux<BankAccountWithdrawResponse> findAll() {
        return bankAccountWithdrawRepository.findAll()
                .flatMap(bankAccountWithdraw -> Mono.just(getBankAccountWithdraw(bankAccountWithdraw)));
    }

    @Override
    public Mono<BankAccountWithdrawResponse> findByCode(GetByCodeQuery query) {
        return bankAccountWithdrawRepository.findByBankAccountWithdrawCode(query.code())
                .flatMap(bankAccountWithdraw -> Mono.just(getBankAccountWithdraw(bankAccountWithdraw)));
    }

    @Override
    public Mono<BankAccountWithdrawAnalyseResponse> analyse(String status, String username, String pharmacyCode, String start, String end) {
        return bankAccountWithdrawRepository.findByStatusAndUsernameAndIssuedAtBetween(status, username, start, end)
                .collectList()
                .map(withdraws -> buildAnalyseResponse(withdraws, start, end));
    }

    private BankAccountWithdrawAnalyseResponse buildAnalyseResponse(List<BankAccountWithdraw> withdraws, String start, String end) {
        // Calculate Global KPIs
        String totalWithdraws = String.valueOf(withdraws.size());
        double totalAmount = withdraws.stream().mapToDouble(BankAccountWithdraw::getAmount).sum();
        double averageWithdrawAmount = withdraws.isEmpty() ? 0 : totalAmount / withdraws.size();
        double maxWithdrawAmount = withdraws.stream().mapToDouble(BankAccountWithdraw::getAmount).max().orElse(0);
        double minWithdrawAmount = withdraws.stream().mapToDouble(BankAccountWithdraw::getAmount).min().orElse(0);

        BankAccountWithdrawAnalyseResponse.GlobalKpi globalKpi = new BankAccountWithdrawAnalyseResponse.GlobalKpi(
                totalWithdraws, totalAmount, averageWithdrawAmount, maxWithdrawAmount, minWithdrawAmount
        );

        // Calculate Status Stats
        Map<String, List<BankAccountWithdraw>> groupedByStatus = withdraws.stream()
                .collect(Collectors.groupingBy(BankAccountWithdraw::getStatus));

        List<BankAccountWithdrawAnalyseResponse.StatusStat> statusStats = groupedByStatus.entrySet().stream()
                .map(entry -> {
                    String statStatus = entry.getKey();
                    String count = String.valueOf(entry.getValue().size());
                    double statTotalAmount = entry.getValue().stream().mapToDouble(BankAccountWithdraw::getAmount).sum();
                    double percentage = withdraws.isEmpty() ? 0 : (statTotalAmount / totalAmount) * 100;
                    return new BankAccountWithdrawAnalyseResponse.StatusStat(statStatus, count, statTotalAmount, percentage);
                })
                .collect(Collectors.toList());

        // Calculate Top Pharmas
        Map<String, List<BankAccountWithdraw>> groupedByPharma = withdraws.stream()
                .collect(Collectors.groupingBy(BankAccountWithdraw::getPharmacyCode));

        List<BankAccountWithdrawAnalyseResponse.PharmaStat> topPharmas = groupedByPharma.entrySet().stream()
                .map(entry -> {
                    String pharmaCode = entry.getKey();
                    String pharmaName = entry.getValue().get(0).getPharmacyName();
                    String withdrawCount = String.valueOf(entry.getValue().size());
                    double pharmaTotalAmount = entry.getValue().stream().mapToDouble(BankAccountWithdraw::getAmount).sum();
                    double percentageOfTotal = withdraws.isEmpty() ? 0 : (pharmaTotalAmount / totalAmount) * 100;
                    return new BankAccountWithdrawAnalyseResponse.PharmaStat(pharmaCode, pharmaName, withdrawCount, pharmaTotalAmount, percentageOfTotal);
                })
                .sorted(Comparator.comparing(BankAccountWithdrawAnalyseResponse.PharmaStat::totalAmount).reversed())
                .limit(10)
                .collect(Collectors.toList());

        // Calculate Timeline Stats (group by date)
        Map<String, List<BankAccountWithdraw>> groupedByDate = withdraws.stream()
                .collect(Collectors.groupingBy(w -> w.getIssuedAt() != null ? w.getIssuedAt().toString() : "Unknown"));

        List<BankAccountWithdrawAnalyseResponse.TimelineStat> timelineStats = groupedByDate.entrySet().stream()
                .map(entry -> {
                    String period = entry.getKey();
                    String withdrawCount = String.valueOf(entry.getValue().size());
                    double timelineTotalAmount = entry.getValue().stream().mapToDouble(BankAccountWithdraw::getAmount).sum();
                    return new BankAccountWithdrawAnalyseResponse.TimelineStat(period, withdrawCount, timelineTotalAmount);
                })
                .sorted(Comparator.comparing(BankAccountWithdrawAnalyseResponse.TimelineStat::period))
                .collect(Collectors.toList());

        // Calculate Period
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = Duration.between(startDate, endDate).toDays() + 1;

        BankAccountWithdrawAnalyseResponse.Period period = new BankAccountWithdrawAnalyseResponse.Period(start, end, String.valueOf(daysCount));

        return new BankAccountWithdrawAnalyseResponse(globalKpi, statusStats, topPharmas, timelineStats, period);
    }

    private BankAccountWithdrawResponse getBankAccountWithdraw(BankAccountWithdraw bankAccountWithdraw) {
        return new BankAccountWithdrawResponse(
                bankAccountWithdraw.getBankAccountWithdrawId(),
                bankAccountWithdraw.getBankAccountWithdrawCode(),
                bankAccountWithdraw.getMotif(),
                bankAccountWithdraw.getAccountNo(),
                bankAccountWithdraw.getOwnerFullname(),
                bankAccountWithdraw.getAmount(),
                bankAccountWithdraw.getUsername(),
                bankAccountWithdraw.getTransactionNo(),
                bankAccountWithdraw.getIssuedAt(),
                bankAccountWithdraw.getStatus(),
                bankAccountWithdraw.getPharmacyCode(),
                bankAccountWithdraw.getPharmacyName(),
                bankAccountWithdraw.getLogCreatedAt(),
                bankAccountWithdraw.getLogCreatedDate(),
                bankAccountWithdraw.getLogCreatedMonth(),
                bankAccountWithdraw.getLogCreatedYear());
    }
}



