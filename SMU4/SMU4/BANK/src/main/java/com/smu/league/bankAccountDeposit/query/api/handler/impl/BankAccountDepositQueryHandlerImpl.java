package com.smu.league.bankAccountDeposit.query.api.handler.impl;

import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositQueryHandler;
import com.smu.league.bankAccountDeposit.query.api.repository.BankAccountDepositRepository;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositAnalyseResponse;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositResponse;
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
public class BankAccountDepositQueryHandlerImpl implements BankAccountDepositQueryHandler {
    private final BankAccountDepositRepository bankAccountDepositRepository;

    @Override
    public Flux<BankAccountDepositResponse> findAll() {
        return bankAccountDepositRepository.findAll()
                .flatMap(bankAccountDeposit -> Mono.just(getBankAccountDeposit(bankAccountDeposit)));
    }

    @Override
    public Mono<BankAccountDepositResponse> findByCode(GetByCodeQuery query) {
        return bankAccountDepositRepository.findByBankAccountDepositCode(query.code())
                .flatMap(bankAccountDeposit -> Mono.just(getBankAccountDeposit(bankAccountDeposit)));
    }

    @Override
    public Mono<BankAccountDepositAnalyseResponse> analyse(String status, String username, String pharmacyCode, String start, String end) {
        return bankAccountDepositRepository.findByStatusAndUsernameAndIssuedAtBetween(status, username, start, end)
                .collectList()
                .map(deposits -> buildAnalyseResponse(deposits, start, end));
    }

    private BankAccountDepositAnalyseResponse buildAnalyseResponse(List<BankAccountDeposit> deposits, String start, String end) {
        // Calculate Global KPIs
        String totalDeposits = String.valueOf(deposits.size());
        double totalAmount = deposits.stream().mapToDouble(BankAccountDeposit::getAmount).sum();
        double averageDepositAmount = deposits.isEmpty() ? 0 : totalAmount / deposits.size();
        double maxDepositAmount = deposits.stream().mapToDouble(BankAccountDeposit::getAmount).max().orElse(0);
        double minDepositAmount = deposits.stream().mapToDouble(BankAccountDeposit::getAmount).min().orElse(0);

        BankAccountDepositAnalyseResponse.GlobalKpi globalKpi = new BankAccountDepositAnalyseResponse.GlobalKpi(
                totalDeposits, totalAmount, averageDepositAmount, maxDepositAmount, minDepositAmount
        );

        // Calculate Status Stats
        Map<String, List<BankAccountDeposit>> groupedByStatus = deposits.stream()
                .collect(Collectors.groupingBy(BankAccountDeposit::getStatus));

        List<BankAccountDepositAnalyseResponse.StatusStat> statusStats = groupedByStatus.entrySet().stream()
                .map(entry -> {
                    String statStatus = entry.getKey();
                    String count = String.valueOf(entry.getValue().size());
                    double statTotalAmount = entry.getValue().stream().mapToDouble(BankAccountDeposit::getAmount).sum();
                    double percentage = deposits.isEmpty() ? 0 : (statTotalAmount / totalAmount) * 100;
                    return new BankAccountDepositAnalyseResponse.StatusStat(statStatus, count, statTotalAmount, percentage);
                })
                .collect(Collectors.toList());

        // Calculate Top Pharmas
        Map<String, List<BankAccountDeposit>> groupedByPharma = deposits.stream()
                .collect(Collectors.groupingBy(BankAccountDeposit::getPharmacyCode));

        List<BankAccountDepositAnalyseResponse.PharmaStat> topPharmas = groupedByPharma.entrySet().stream()
                .map(entry -> {
                    String pharmaCode = entry.getKey();
                    String pharmaName = entry.getValue().get(0).getPharmacyName();
                    String depositCount = String.valueOf(entry.getValue().size());
                    double pharmaTotalAmount = entry.getValue().stream().mapToDouble(BankAccountDeposit::getAmount).sum();
                    double percentageOfTotal = deposits.isEmpty() ? 0 : (pharmaTotalAmount / totalAmount) * 100;
                    return new BankAccountDepositAnalyseResponse.PharmaStat(pharmaCode, pharmaName, depositCount, pharmaTotalAmount, percentageOfTotal);
                })
                .sorted(Comparator.comparing(BankAccountDepositAnalyseResponse.PharmaStat::totalAmount).reversed())
                .limit(10)
                .collect(Collectors.toList());

        // Calculate Timeline Stats (group by date)
        Map<String, List<BankAccountDeposit>> groupedByDate = deposits.stream()
                .collect(Collectors.groupingBy(d -> d.getIssuedAt() != null ? d.getIssuedAt().toString() : "Unknown"));

        List<BankAccountDepositAnalyseResponse.TimelineStat> timelineStats = groupedByDate.entrySet().stream()
                .map(entry -> {
                    String period = entry.getKey();
                    String depositCount = String.valueOf(entry.getValue().size());
                    double timelineTotalAmount = entry.getValue().stream().mapToDouble(BankAccountDeposit::getAmount).sum();
                    return new BankAccountDepositAnalyseResponse.TimelineStat(period, depositCount, timelineTotalAmount);
                })
                .sorted(Comparator.comparing(BankAccountDepositAnalyseResponse.TimelineStat::period))
                .collect(Collectors.toList());

        // Calculate Period
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = Duration.between(startDate, endDate).toDays() + 1;

        BankAccountDepositAnalyseResponse.Period period = new BankAccountDepositAnalyseResponse.Period(start, end, String.valueOf(daysCount));

        return new BankAccountDepositAnalyseResponse(globalKpi, statusStats, topPharmas, timelineStats, period);
    }

    private BankAccountDepositResponse getBankAccountDeposit(BankAccountDeposit bankAccountDeposit) {
        return new BankAccountDepositResponse(
                bankAccountDeposit.getBankAccountDepositId(),
                bankAccountDeposit.getBankAccountDepositCode(),
                bankAccountDeposit.getMotif(),
                bankAccountDeposit.getAccountNo(),
                bankAccountDeposit.getOwnerFullname(),
                bankAccountDeposit.getAmount(),
                bankAccountDeposit.getUsername(),
                bankAccountDeposit.getTransactionNo(),
                bankAccountDeposit.getIssuedAt(),
                bankAccountDeposit.getStatus(),
                bankAccountDeposit.getPharmacyCode(),
                bankAccountDeposit.getPharmacyName(),
                bankAccountDeposit.getLogCreatedAt(),
                bankAccountDeposit.getLogCreatedDate(),
                bankAccountDeposit.getLogCreatedMonth(),
                bankAccountDeposit.getLogCreatedYear());
    }
}



