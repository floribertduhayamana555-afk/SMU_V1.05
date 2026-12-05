package com.smu.league.purchase.purchaseinvoice.query.api.handler.impl;

import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.purchase.purchaseinvoice.core.model.Purchase;
import com.smu.league.purchase.purchaseinvoice.query.api.handler.PurchaseQueryHandler;
import com.smu.league.purchase.purchaseinvoice.query.api.repository.PurchaseRepository;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseAnalyseResponse;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseResponse;
import com.smu.league.purchase.purchaseinvoicedet.core.model.PurchaseDet;
import com.smu.league.purchase.purchaseinvoicedet.query.api.repository.PurchaseDetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseQueryHandlerImpl implements PurchaseQueryHandler {

    private final PurchaseRepository purchaseRepository;
    private final PurchaseDetRepository purchaseDetRepository;

    @Override
    public Flux<PurchaseResponse> getAll() {
        return purchaseRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<PurchaseResponse> getByCode(GetByCodeQuery query) {
        return purchaseRepository.findByPurchaseCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<PurchaseResponse> getByStatus(com.smu.league.feign.query.query.GetByStatusQuery query) {
        return purchaseRepository.findByStatus(query.status()).map(this::toResponse);
    }

    @Override
    public PurchaseResponse toResponse(Purchase e) {
        return new PurchaseResponse(
                e.getPurchaseId(),
                e.getPurchaseCode(),
                e.getInvoiceDate(),
                e.getPrice(),
                e.getSupplierCode(),
                e.getSupplierName(),
                e.getUsername(),
                e.getStatus(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }


    //Analyse


    public Mono<PurchaseAnalyseResponse> analyse(
            String status,
            String username,
            String pharmacyCode,
            String start,
            String end)
    {
        return purchaseRepository
                .findByStatusAndUsernameAndRecordDateBetween(STATUS.ENABLE.getCode(), username, start, end)
                .collectList()
                .flatMap(purchases -> {

                    List<String> purchaseCodes = purchases.stream()
                            .map(Purchase::getPurchaseCode)
                            .toList();

                    return purchaseDetRepository
                            .findByPurchaseCodeIn(purchaseCodes)
                            .collectList()
                            .map(dets -> buildResponse(purchases, dets, start, end));
                });
    }

    private PurchaseAnalyseResponse buildResponse(
            List<Purchase> purchases,
            List<PurchaseDet> dets,
            String dateDebut,
            String dateFin) {

        // KPIs globaux
        double totalAmount = purchases.stream().mapToDouble(Purchase::getPrice).sum();
        double totalQty = purchases.stream().mapToDouble(Purchase::getQty).sum();
        String totalInvoices = String.valueOf(purchases.size());
        String totalDetLines = String.valueOf(dets.size());
        double avg = purchases.size() > 0 ? totalAmount / purchases.size() : 0;
        double max = purchases.stream().mapToDouble(Purchase::getPrice).max().orElse(0);
        double min = purchases.stream().mapToDouble(Purchase::getPrice).min().orElse(0);

        var globalKpi = new PurchaseAnalyseResponse.GlobalKpi(
                totalInvoices, totalDetLines, totalAmount, totalQty, avg, max, min);

        // Par statut
        var statusStats = purchases.stream()
                .collect(Collectors.groupingBy(p -> p.getStatus() == null ? "UNKNOWN" : p.getStatus()))
                .entrySet().stream()
                .map(e -> {
                    double sAmount = e.getValue().stream().mapToDouble(Purchase::getPrice).sum();
                    return new PurchaseAnalyseResponse.StatusStat(
                            e.getKey(),
                            String.valueOf(e.getValue().size()),
                            sAmount,
                            totalAmount > 0 ? sAmount / totalAmount * 100 : 0);
                }).toList();

        // Top fournisseurs
        var topSuppliers = dets.stream()
                .collect(Collectors.groupingBy(PurchaseDet::getSupplierCode))
                .entrySet().stream()
                .map(e -> {
                    PurchaseDet first = e.getValue().get(0);
                    double sAmount = e.getValue().stream().mapToDouble(PurchaseDet::getAmount).sum();
                    double sQty = e.getValue().stream().mapToDouble(PurchaseDet::getQty).sum();
                    double detTotal = dets.stream().mapToDouble(PurchaseDet::getAmount).sum();
                    return new PurchaseAnalyseResponse.SupplierStat(
                            e.getKey(), first.getSupplierName(),
                            String.valueOf(e.getValue().size()),
                            sAmount, sQty,
                            detTotal > 0 ? sAmount / detTotal * 100 : 0);
                })
                .sorted(Comparator.comparingDouble(PurchaseAnalyseResponse.SupplierStat::totalAmount).reversed())
                .limit(10).toList();

        // Top pharmas
        var topPharmas = dets.stream()
                .collect(Collectors.groupingBy(PurchaseDet::getPharmaCode))
                .entrySet().stream()
                .map(e -> {
                    PurchaseDet first = e.getValue().get(0);
                    double sAmount = e.getValue().stream().mapToDouble(PurchaseDet::getAmount).sum();
                    double sQty = e.getValue().stream().mapToDouble(PurchaseDet::getQty).sum();
                    double detTotal = dets.stream().mapToDouble(PurchaseDet::getAmount).sum();
                    return new PurchaseAnalyseResponse.PharmaStat(
                            e.getKey(), first.getPharmaName(),
                            String.valueOf(e.getValue().size()),
                            sAmount, sQty,
                            detTotal > 0 ? sAmount / detTotal * 100 : 0);
                })
                .sorted(Comparator.comparingDouble(PurchaseAnalyseResponse.PharmaStat::totalAmount).reversed())
                .limit(10).toList();

        // Familles
        var familyStats = dets.stream()
                .collect(Collectors.groupingBy(PurchaseDet::getFamilyCode))
                .entrySet().stream()
                .map(e -> {
                    PurchaseDet first = e.getValue().get(0);
                    double sAmount = e.getValue().stream().mapToDouble(PurchaseDet::getAmount).sum();
                    double detTotal = dets.stream().mapToDouble(PurchaseDet::getAmount).sum();
                    return new PurchaseAnalyseResponse.FamilyStat(
                            e.getKey(), first.getFamilyName(),
                            String.valueOf(e.getValue().size()),
                            sAmount,
                            detTotal > 0 ? sAmount / detTotal * 100 : 0);
                })
                .sorted(Comparator.comparingDouble(PurchaseAnalyseResponse.FamilyStat::totalAmount).reversed())
                .toList();

        // Types
        var typeStats = dets.stream()
                .collect(Collectors.groupingBy(PurchaseDet::getTypeCode))
                .entrySet().stream()
                .map(e -> {
                    PurchaseDet first = e.getValue().get(0);
                    double sAmount = e.getValue().stream().mapToDouble(PurchaseDet::getAmount).sum();
                    double detTotal = dets.stream().mapToDouble(PurchaseDet::getAmount).sum();
                    return new PurchaseAnalyseResponse.TypeStat(
                            e.getKey(), first.getTypeName(),
                            String.valueOf(e.getValue().size()),
                            sAmount,
                            detTotal > 0 ? sAmount / detTotal * 100 : 0);
                })
                .sorted(Comparator.comparingDouble(PurchaseAnalyseResponse.TypeStat::totalAmount).reversed())
                .toList();

        // Unités
        var unitStats = dets.stream()
                .collect(Collectors.groupingBy(PurchaseDet::getUnitCode))
                .entrySet().stream()
                .map(e -> {
                    PurchaseDet first = e.getValue().get(0);
                    double sQty = e.getValue().stream().mapToDouble(PurchaseDet::getQty).sum();
                    return new PurchaseAnalyseResponse.UnitStat(
                            e.getKey(), first.getUnitName(),
                            String.valueOf(e.getValue().size()),
                            sQty);
                })
                .sorted(Comparator.comparingDouble(PurchaseAnalyseResponse.UnitStat::totalQuantity).reversed())
                .toList();

        // Packages
        var packageStats = dets.stream()
                .collect(Collectors.groupingBy(PurchaseDet::getPackageCode))
                .entrySet().stream()
                .map(e -> {
                    PurchaseDet first = e.getValue().get(0);
                    double sQty = e.getValue().stream().mapToDouble(PurchaseDet::getQty).sum();
                    return new PurchaseAnalyseResponse.PackageStat(
                            e.getKey(), first.getPackageName(),
                            String.valueOf(e.getValue().size()),
                            sQty);
                })
                .sorted(Comparator.comparingDouble(PurchaseAnalyseResponse.PackageStat::totalQuantity).reversed())
                .toList();

        // Timeline
        var timelineStats = purchases.stream()
                .collect(Collectors.groupingBy(Purchase::getRecordDate))
                .entrySet().stream()
                .map(e -> new PurchaseAnalyseResponse.TimelineStat(
                        e.getKey(),
                        String.valueOf(e.getValue().size()),
                        e.getValue().stream().mapToDouble(Purchase::getPrice).sum(),
                        e.getValue().stream().mapToDouble(Purchase::getQty).sum()
                ))
                .sorted(Comparator.comparing(PurchaseAnalyseResponse.TimelineStat::period))
                .toList();

        // Top drugs
        var topDrugs = dets.stream()
                .collect(Collectors.groupingBy(PurchaseDet::getDrugCode))
                .entrySet().stream()
                .map(e -> {
                    PurchaseDet first = e.getValue().get(0);
                    return new PurchaseAnalyseResponse.DrugStat(
                            e.getKey(), first.getDrugName(),
                            e.getValue().stream().mapToDouble(PurchaseDet::getQty).sum(),
                            e.getValue().stream().mapToDouble(PurchaseDet::getAmount).sum(),
                            first.getPa(),
                            String.valueOf(e.getValue().size())
                    );
                })
                .sorted(Comparator.comparingDouble(PurchaseAnalyseResponse.DrugStat::totalQuantity).reversed())
                .limit(10).toList();

        // Alertes péremption
        var expirationAlerts = dets.stream()
                .filter(d -> d.getExpirationStatus() != null &&
                        !d.getExpirationStatus().equalsIgnoreCase("OK"))
                .map(d -> new PurchaseAnalyseResponse.ExpirationAlert(
                        d.getDrugCode(), d.getDrugName(), d.getLot(),
                        d.getExpiration(), d.getExpirationStatus(),
                        d.getQty(), d.getSupplierName()
                ))
                .toList();

        String daysCount = String.valueOf(
                ChronoUnit.DAYS.between(LocalDate.parse(dateDebut), LocalDate.parse(dateFin)));

        var period = new PurchaseAnalyseResponse.Period(
                dateDebut, dateFin, daysCount
        );

        return new PurchaseAnalyseResponse(
                globalKpi, statusStats, topSuppliers, topPharmas,
                familyStats, typeStats, unitStats, packageStats,
                timelineStats, topDrugs, expirationAlerts, period
        );
    }




}
