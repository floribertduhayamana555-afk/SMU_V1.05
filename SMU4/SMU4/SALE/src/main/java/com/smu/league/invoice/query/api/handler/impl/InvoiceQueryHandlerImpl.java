package com.smu.league.invoice.query.api.handler.impl;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoice.core.model.Invoice;
import com.smu.league.invoice.query.api.handler.InvoiceQueryHandler;
import com.smu.league.invoice.query.api.repository.InvoiceRepository;
import com.smu.league.invoice.query.api.response.InvoiceAnalyseResponse;
import com.smu.league.invoice.query.api.response.InvoiceResponse;
import com.smu.league.invoicedet.core.model.InvoiceDet;
import com.smu.league.invoicedet.query.api.repository.InvoiceDetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceQueryHandlerImpl implements InvoiceQueryHandler {

    private final InvoiceRepository repository;
    private final InvoiceDetRepository invoiceDetRepository;

    @Override
    public Flux<InvoiceResponse> getAll() {
        return repository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<InvoiceResponse> getByCode(GetByCodeQuery query) {
        return repository.findByInvoiceCode(query.code()).map(this::toResponse);
    }

    @Override
    public Mono<InvoiceAnalyseResponse> analyse(String username, String pharmacyCode, String start, String end) {
        return repository.findByUsernameAndPharmaCodeAndRecordDateBetween(username, pharmacyCode, start, end)
                .collectList()
                .flatMap(invoices -> {
                    List<String> invoiceCodes = invoices.stream()
                            .map(Invoice::getInvoiceCode)
                            .toList();

                    return invoiceDetRepository.findByInvoiceCodeIn(invoiceCodes)
                            .collectList()
                            .map(dets -> buildAnalyseResponse(invoices, dets, start, end));
                });
    }

    private InvoiceAnalyseResponse buildAnalyseResponse(List<Invoice> invoices, List<InvoiceDet> dets, String start, String end) {
        // Calculate Global KPIs
        String totalInvoices = String.valueOf(invoices.size());
        double totalAmount = invoices.stream().mapToDouble(Invoice::getAmount).sum();
        double totalQuantity = invoices.stream().mapToDouble(Invoice::getQty).sum();
        double averageInvoiceAmount = invoices.isEmpty() ? 0 : totalAmount / invoices.size();
        double maxInvoiceAmount = invoices.stream().mapToDouble(Invoice::getAmount).max().orElse(0);
        double minInvoiceAmount = invoices.stream().mapToDouble(Invoice::getAmount).min().orElse(0);

        InvoiceAnalyseResponse.GlobalKpi globalKpi = new InvoiceAnalyseResponse.GlobalKpi(
                totalInvoices, totalAmount, totalQuantity, averageInvoiceAmount, maxInvoiceAmount, minInvoiceAmount
        );

        // Calculate Status Stats
        Map<String, List<Invoice>> groupedByStatus = invoices.stream()
                .collect(Collectors.groupingBy(Invoice::getStatus));

        List<InvoiceAnalyseResponse.StatusStat> statusStats = groupedByStatus.entrySet().stream()
                .map(entry -> {
                    String statStatus = entry.getKey();
                    String count = String.valueOf(entry.getValue().size());
                    double statTotalAmount = entry.getValue().stream().mapToDouble(Invoice::getAmount).sum();
                    double statTotalQuantity = entry.getValue().stream().mapToDouble(Invoice::getQty).sum();
                    double percentage = invoices.isEmpty() ? 0 : (statTotalAmount / totalAmount) * 100;
                    return new InvoiceAnalyseResponse.StatusStat(statStatus, count, statTotalAmount, statTotalQuantity, percentage);
                })
                .collect(Collectors.toList());

       // Calculate Top Pharmas
        Map<String, List<Invoice>> groupedByPharma = invoices.stream()
                .collect(Collectors.groupingBy(Invoice::getPharmaCode));

        List<InvoiceAnalyseResponse.PharmaStat> topPharmas = groupedByPharma.entrySet().stream()
                .map(entry -> {
                    String pharmaCode = entry.getKey();
                    String pharmaName = entry.getValue().get(0).getPharmaName();
                    String invoiceCount = String.valueOf(entry.getValue().size());
                    double pharmaTotalAmount = entry.getValue().stream().mapToDouble(Invoice::getAmount).sum();
                    double pharmaTotalQuantity = entry.getValue().stream().mapToDouble(Invoice::getQty).sum();
                    double percentageOfTotal = invoices.isEmpty() ? 0 : (pharmaTotalAmount / totalAmount) * 100;
                    return new InvoiceAnalyseResponse.PharmaStat(pharmaCode, pharmaName, invoiceCount, pharmaTotalAmount, pharmaTotalQuantity, percentageOfTotal);
                })
                .sorted(Comparator.comparing(InvoiceAnalyseResponse.PharmaStat::totalAmount).reversed())
                .limit(10)
                .collect(Collectors.toList());

        // Calculate Top Drugs using invoice details
        Map<String, List<InvoiceDet>> groupedByDrug = dets.stream()
                .collect(Collectors.groupingBy(InvoiceDet::getDrugCode));

        List<InvoiceAnalyseResponse.DrugStat> topDrugs = groupedByDrug.entrySet().stream()
                .map(entry -> {
                    InvoiceDet first = entry.getValue().get(0);
                    double drugTotalQuantity = entry.getValue().stream().mapToDouble(InvoiceDet::getQty).sum();
                    double drugTotalAmount = entry.getValue().stream().mapToDouble(InvoiceDet::getAmount).sum();
                    return new InvoiceAnalyseResponse.DrugStat(
                            first.getDrugCode(),
                            first.getDrugName(),
                            drugTotalQuantity,
                            drugTotalAmount,
                            String.valueOf(entry.getValue().size())
                    );
                })
                .sorted(Comparator.comparing(InvoiceAnalyseResponse.DrugStat::totalQuantity).reversed())
                .limit(10)
                .collect(Collectors.toList());

        // Calculate Timeline Stats (group by recordDate)
        Map<String, List<Invoice>> groupedByDate = invoices.stream()
                .collect(Collectors.groupingBy(Invoice::getRecordDate));

        List<InvoiceAnalyseResponse.TimelineStat> timelineStats = groupedByDate.entrySet().stream()
                .map(entry -> {
                    String period = entry.getKey();
                    String invoiceCount = String.valueOf(entry.getValue().size());
                    double timelineTotalAmount = entry.getValue().stream().mapToDouble(Invoice::getAmount).sum();
                    double timelineTotalQuantity = entry.getValue().stream().mapToDouble(Invoice::getQty).sum();
                    return new InvoiceAnalyseResponse.TimelineStat(period, invoiceCount, timelineTotalAmount, timelineTotalQuantity);
                })
                .sorted(Comparator.comparing(InvoiceAnalyseResponse.TimelineStat::period))
                .collect(Collectors.toList());

        // Calculate Period
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        InvoiceAnalyseResponse.Period period = new InvoiceAnalyseResponse.Period(start, end, String.valueOf(daysCount));

        return new InvoiceAnalyseResponse(globalKpi, statusStats, topPharmas, topDrugs, timelineStats, period);
    }

//    @Override
//    public Flux<InvoiceResponse> getByStatus(GetByStatusQuery query) {
//        return repository.findByStatus(query.status()).map(this::toResponse);
//    }

    private InvoiceResponse toResponse(Invoice e) {
        return new InvoiceResponse(
                e.getInvoiceId(),
                e.getInvoiceCode(),
                e.getPharmaCode(),
                e.getPharmaName(),
                e.getAmount(),
                e.getQty(),
                e.getUsername(),
                e.getStatus(),
                e.getRecordDate(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }
}
