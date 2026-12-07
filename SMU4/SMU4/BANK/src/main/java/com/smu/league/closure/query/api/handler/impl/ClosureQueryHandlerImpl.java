package com.smu.league.closure.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.query.api.handler.ClosureQueryHandler;
import com.smu.league.closure.query.api.repository.ClosureRepository;
import com.smu.league.closure.query.api.response.ClosureAnalyseResponse;
import com.smu.league.closure.query.api.response.ClosureResponse;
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
public class ClosureQueryHandlerImpl implements ClosureQueryHandler {
    private final ClosureRepository closureRepository;

    @Override
    public Flux<ClosureResponse> findAll() {
        return closureRepository.findAll()
                .flatMap(closure -> Mono.just(getClosure(closure)));
    }

    @Override
    public Mono<ClosureResponse> findByCode(GetByCodeQuery query) {
        return closureRepository.findByClosureCode(query.code())
                .flatMap(closure -> Mono.just(getClosure(closure)));
    }

    @Override
    public Mono<ClosureAnalyseResponse> analyse(String status, String username, String pharmacyCode, String start, String end) {
        return closureRepository.findByStatusAndUsernameAndIssuedAtBetween(status, username, start, end)
                .collectList()
                .map(closures -> buildAnalyseResponse(closures, start, end));
    }

    private ClosureAnalyseResponse buildAnalyseResponse(List<Closure> closures, String start, String end) {
        // Calculate Global KPIs
        String totalClosures = String.valueOf(closures.size());
        double totalAmount = closures.stream().mapToDouble(Closure::getAmount).sum();
        double totalPhysicalAmount = closures.stream().mapToDouble(Closure::getPhysicalAmount).sum();
        double totalPerte = closures.stream().mapToDouble(Closure::getPerte).sum();
        double totalExcess = closures.stream().mapToDouble(Closure::getExcess).sum();
        double averageClosureAmount = closures.isEmpty() ? 0 : totalAmount / closures.size();
        double maxClosureAmount = closures.stream().mapToDouble(Closure::getAmount).max().orElse(0);
        double minClosureAmount = closures.stream().mapToDouble(Closure::getAmount).min().orElse(0);

        ClosureAnalyseResponse.GlobalKpi globalKpi = new ClosureAnalyseResponse.GlobalKpi(
                totalClosures, totalAmount, totalPhysicalAmount, totalPerte, totalExcess,
                averageClosureAmount, maxClosureAmount, minClosureAmount
        );

        // Calculate Status Stats
        Map<String, List<Closure>> groupedByStatus = closures.stream()
                .collect(Collectors.groupingBy(Closure::getStatus));

        List<ClosureAnalyseResponse.StatusStat> statusStats = groupedByStatus.entrySet().stream()
                .map(entry -> {
                    String statStatus = entry.getKey();
                    String count = String.valueOf(entry.getValue().size());
                    double statTotalAmount = entry.getValue().stream().mapToDouble(Closure::getAmount).sum();
                    double statTotalPhysicalAmount = entry.getValue().stream().mapToDouble(Closure::getPhysicalAmount).sum();
                    double statTotalPerte = entry.getValue().stream().mapToDouble(Closure::getPerte).sum();
                    double statTotalExcess = entry.getValue().stream().mapToDouble(Closure::getExcess).sum();
                    double percentage = closures.isEmpty() ? 0 : (statTotalAmount / totalAmount) * 100;
                    return new ClosureAnalyseResponse.StatusStat(statStatus, count, statTotalAmount, statTotalPhysicalAmount, statTotalPerte, statTotalExcess, percentage);
                })
                .collect(Collectors.toList());

        // Calculate Top Pharmas
        Map<String, List<Closure>> groupedByPharma = closures.stream()
                .collect(Collectors.groupingBy(Closure::getPharmacyCode));

        List<ClosureAnalyseResponse.PharmaStat> topPharmas = groupedByPharma.entrySet().stream()
                .map(entry -> {
                    String pharmaCode = entry.getKey();
                    String pharmaName = entry.getValue().get(0).getPharmacyName();
                    String closureCount = String.valueOf(entry.getValue().size());
                    double pharmaTotalAmount = entry.getValue().stream().mapToDouble(Closure::getAmount).sum();
                    double pharmaTotalPhysicalAmount = entry.getValue().stream().mapToDouble(Closure::getPhysicalAmount).sum();
                    double pharmaTotalPerte = entry.getValue().stream().mapToDouble(Closure::getPerte).sum();
                    double pharmaTotalExcess = entry.getValue().stream().mapToDouble(Closure::getExcess).sum();
                    double percentageOfTotal = closures.isEmpty() ? 0 : (pharmaTotalAmount / totalAmount) * 100;
                    return new ClosureAnalyseResponse.PharmaStat(pharmaCode, pharmaName, closureCount, pharmaTotalAmount, pharmaTotalPhysicalAmount, pharmaTotalPerte, pharmaTotalExcess, percentageOfTotal);
                })
                .sorted(Comparator.comparing(ClosureAnalyseResponse.PharmaStat::totalAmount).reversed())
                .limit(10)
                .collect(Collectors.toList());

        // Calculate Timeline Stats (group by date)
        Map<String, List<Closure>> groupedByDate = closures.stream()
                .collect(Collectors.groupingBy(c -> c.getIssuedAt() != null ? c.getIssuedAt().toString() : "Unknown"));

        List<ClosureAnalyseResponse.TimelineStat> timelineStats = groupedByDate.entrySet().stream()
                .map(entry -> {
                    String period = entry.getKey();
                    String closureCount = String.valueOf(entry.getValue().size());
                    double timelineTotalAmount = entry.getValue().stream().mapToDouble(Closure::getAmount).sum();
                    double timelineTotalPhysicalAmount = entry.getValue().stream().mapToDouble(Closure::getPhysicalAmount).sum();
                    double timelineTotalPerte = entry.getValue().stream().mapToDouble(Closure::getPerte).sum();
                    double timelineTotalExcess = entry.getValue().stream().mapToDouble(Closure::getExcess).sum();
                    return new ClosureAnalyseResponse.TimelineStat(period, closureCount, timelineTotalAmount, timelineTotalPhysicalAmount, timelineTotalPerte, timelineTotalExcess);
                })
                .sorted(Comparator.comparing(ClosureAnalyseResponse.TimelineStat::period))
                .collect(Collectors.toList());

        // Calculate Period
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = Duration.between(startDate, endDate).toDays() + 1;

        ClosureAnalyseResponse.Period period = new ClosureAnalyseResponse.Period(start, end, String.valueOf(daysCount));

        return new ClosureAnalyseResponse(globalKpi, statusStats, topPharmas, timelineStats, period);
    }

    private ClosureResponse getClosure(Closure closure) {
        return new ClosureResponse(closure.getClosureId(),
                closure.getClosureCode(),
                closure.getUsername(),
                closure.getAmount(),
                closure.getPhysicalAmount(),
                closure.getPerte(),
                closure.getExcess(),
                closure.getIssuedAt(),
                closure.getPharmacyCode(),
                closure.getPharmacyName(),
                closure.getStatus(),
                closure.getLogCreatedAt(),
                closure.getLogCreatedDate(),
                closure.getLogCreatedMonth(),
                closure.getLogCreatedYear());
    }
}
