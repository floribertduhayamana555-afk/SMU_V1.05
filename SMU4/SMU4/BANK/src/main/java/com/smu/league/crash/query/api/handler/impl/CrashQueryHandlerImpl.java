package com.smu.league.crash.query.api.handler.impl;

import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.query.query.CrashSumQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.query.api.response.CrashAnalyseResponse;
import com.smu.league.crash.query.api.response.CrashSumByStatusResponse;
import com.smu.league.crash.query.api.handler.CrashQueryHandler;
import com.smu.league.crash.query.api.repository.CrashRepository;
import com.smu.league.crash.query.api.response.CrashResponse;
import com.smu.league.feign.query.query.GetByDateAndUserAndPharmacyAndStatusQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class CrashQueryHandlerImpl implements CrashQueryHandler {
    private final CrashRepository crashRepository;

    @Override
    public Flux<CrashResponse> findAll() {
        return crashRepository.findAll()
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Flux<CrashResponse> findByClose(GetByDateAndUserAndPharmacyAndStatusQuery query) {
        return crashRepository.findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus(query.dates(), query.username(), query.pharmacy(), STATUS.INVALID.getCode())
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Mono<CrashResponse> findByCode(GetByCodeQuery query) {
        return crashRepository.findByCrashCode(query.code())
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Mono<CrashAnalyseResponse> analyse(String status, String username, String pharmacyCode, String start, String end) {
        return crashRepository.findByStatusAndUsernameAndLogCreatedDateBetween(status, username, start, end)
                .collectList()
                .map(crashes -> buildAnalyseResponse(crashes, start, end));
    }

    private CrashAnalyseResponse buildAnalyseResponse(List<Crash> crashes, String start, String end) {
        // Calculate Global KPIs
        String totalCrashes = String.valueOf(crashes.size());
        double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
        double averageCrashAmount = crashes.isEmpty() ? 0 : totalAmount / crashes.size();
        double maxCrashAmount = crashes.stream().mapToDouble(Crash::getAmount).max().orElse(0);
        double minCrashAmount = crashes.stream().mapToDouble(Crash::getAmount).min().orElse(0);

        CrashAnalyseResponse.GlobalKpi globalKpi = new CrashAnalyseResponse.GlobalKpi(
                totalCrashes, totalAmount, averageCrashAmount, maxCrashAmount, minCrashAmount
        );

        // Calculate Status Stats
        Map<String, List<Crash>> groupedByStatus = crashes.stream()
                .collect(Collectors.groupingBy(Crash::getStatus));

        List<CrashAnalyseResponse.StatusStat> statusStats = groupedByStatus.entrySet().stream()
                .map(entry -> {
                    String statStatus = entry.getKey();
                    String count = String.valueOf(entry.getValue().size());
                    double statTotalAmount = entry.getValue().stream().mapToDouble(Crash::getAmount).sum();
                    double percentage = crashes.isEmpty() ? 0 : (statTotalAmount / totalAmount) * 100;
                    return new CrashAnalyseResponse.StatusStat(statStatus, count, statTotalAmount, percentage);
                })
                .collect(Collectors.toList());

        // Calculate Top Pharmas
        Map<String, List<Crash>> groupedByPharma = crashes.stream()
                .collect(Collectors.groupingBy(Crash::getPharmacyCode));

        List<CrashAnalyseResponse.PharmaStat> topPharmas = groupedByPharma.entrySet().stream()
                .map(entry -> {
                    String pharmaCode = entry.getKey();
                    String pharmaName = entry.getValue().get(0).getPharmacyName();
                    String crashCount = String.valueOf(entry.getValue().size());
                    double pharmaTotalAmount = entry.getValue().stream().mapToDouble(Crash::getAmount).sum();
                    double percentageOfTotal = crashes.isEmpty() ? 0 : (pharmaTotalAmount / totalAmount) * 100;
                    return new CrashAnalyseResponse.PharmaStat(pharmaCode, pharmaName, crashCount, pharmaTotalAmount, percentageOfTotal);
                })
                .sorted(Comparator.comparing(CrashAnalyseResponse.PharmaStat::totalAmount).reversed())
                .limit(10)
                .collect(Collectors.toList());

        // Calculate Timeline Stats (group by date)
        Map<String, List<Crash>> groupedByDate = crashes.stream()
                .collect(Collectors.groupingBy(c -> c.getLogCreatedDate() != null ? c.getLogCreatedDate() : "Unknown"));

        List<CrashAnalyseResponse.TimelineStat> timelineStats = groupedByDate.entrySet().stream()
                .map(entry -> {
                    String period = entry.getKey();
                    String crashCount = String.valueOf(entry.getValue().size());
                    double timelineTotalAmount = entry.getValue().stream().mapToDouble(Crash::getAmount).sum();
                    return new CrashAnalyseResponse.TimelineStat(period, crashCount, timelineTotalAmount);
                })
                .sorted(Comparator.comparing(CrashAnalyseResponse.TimelineStat::period))
                .collect(Collectors.toList());

        // Calculate Period
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = Duration.between(startDate, endDate).toDays() + 1;

        CrashAnalyseResponse.Period period = new CrashAnalyseResponse.Period(start, end, String.valueOf(daysCount));

        return new CrashAnalyseResponse(globalKpi, statusStats, topPharmas, timelineStats, period);
    }




    @Override
    public Mono<CrashSumByStatusResponse> getSumByStatus(CrashSumQuery query) {
        return crashRepository.findByPharmacyCodeAndStatus(query.pharmacyCode(), query.status())
                .collectList()
                .map(crashes -> {
                    double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                    String pharmacyName = crashes.isEmpty() ? null : crashes.get(0).getPharmacyName();

                    // 1. Trier les lignes (par exemple, de la plus petite à la plus grande)
                    crashes.sort(Comparator.comparing(Crash::getAmount));

                    // 2. Utilisation d'une Map<Montant, Combinaison> pour éliminer les doublons
                    Map<Double, CrashSumByStatusResponse.RetraitCombination> resultatsMap = new HashMap<>();

                    // On génère les combinaisons (max 3 lignes par combinaison)
                    genererCombinaisons(crashes, new ArrayList<>(), 0, 0, 3, resultatsMap);

                    // 3. On extrait les valeurs uniques de la Map et on les trie par montant
                    List<CrashSumByStatusResponse.RetraitCombination> combinations = new ArrayList<>(resultatsMap.values());
                    combinations.sort(Comparator.comparing(CrashSumByStatusResponse.RetraitCombination::montantTotalProbality));

                    return new CrashSumByStatusResponse(
                            totalAmount,
                            query.pharmacyCode(),
                            pharmacyName,
                            query.status(),
                            combinations
                    );
                });
    }



//
//    @Override
//    public Mono<CrashSumByStatusResponse> getSumByStatus(CrashSumQuery query) {
//        return crashRepository.findByPharmacyCodeAndStatus(query.pharmacyCode(), query.status())
//                .collectList()
//                .map(crashes -> {
//                    // 1. Calcul du total général
//                    double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
//                    String pharmacyName = crashes.isEmpty() ? null : crashes.get(0).getPharmacyName();
//
//                    // 2. Trier les lignes par montant croissant pour faciliter les combinaisons
//                    crashes.sort(Comparator.comparing(Crash::getAmount));
//
//                    // 3. Générer toutes les combinaisons possibles
//                    List<CrashSumByStatusResponse.RetraitCombination> combinations = new ArrayList<>();
//
//                    // On va lister les combinaisons de 1 à 3 lignes max pour garder la réponse lisible
//                    genererCombinaisons(crashes, new ArrayList<>(), 0, 0, 3, combinations);
//
//                    // 4. Trier les combinaisons par montant croissant pour un affichage propre
//                    combinations.sort(Comparator.comparing(CrashSumByStatusResponse.RetraitCombination::montantTotalProbality));
//
//                    return new CrashSumByStatusResponse(
//                            totalAmount,
//                            query.pharmacyCode(),
//                            pharmacyName,
//                            query.status(),
//                            combinations
//                    );
//                });
//    }

    // On utilise une Map pour stocker les résultats uniques par montant
    private void genererCombinaisons(List<Crash> crashes, List<String> actuels, int index, double sommeActuelle, int maxLignes, Map<Double, CrashSumByStatusResponse.RetraitCombination> resultatsMap) {

        if (actuels.size() > maxLignes) return;

        // Si on a sélectionné au moins une ligne
        if (!actuels.isEmpty()) {
            // ✅ LA MAGIE EST ICI : On utilise putIfAbsent.
            // Si le montant existe déjà dans la Map, on ne fait rien.
            // S'il n'existe pas, on l'ajoute.
            resultatsMap.putIfAbsent(sommeActuelle, new CrashSumByStatusResponse.RetraitCombination(sommeActuelle));
        }

        if (index >= crashes.size()) return;

        // Option 1 : On prend la ligne actuelle
        Crash crash = crashes.get(index);
        actuels.add(crash.getCrashCode() + " (" + crash.getAmount() + ")");
        genererCombinaisons(crashes, actuels, index + 1, sommeActuelle + crash.getAmount(), maxLignes, resultatsMap);

        // Option 2 : On ne prend pas la ligne (Backtracking)
        actuels.remove(actuels.size() - 1);
        genererCombinaisons(crashes, actuels, index + 1, sommeActuelle, maxLignes, resultatsMap);
    }

//    // --- MÉTHODE RÉCURSIVE POUR GÉNÉRER LES COMBINAISONS ---
//    private void genererCombinaisons(List<Crash> crashes, List<String> actuels, int index, double sommeActuelle, int maxLignes, List<CrashSumByStatusResponse.RetraitCombination> resultats) {
//        // Si on a atteint le nombre max de lignes, on arrête
//        if (actuels.size() > maxLignes) return;
//
//        // Si on a sélectionné au moins une ligne, on l'ajoute aux résultats
//        if (!actuels.isEmpty()) {
//            String description = String.join(" + ", actuels);
//            resultats.add(new CrashSumByStatusResponse.RetraitCombination(sommeActuelle, new ArrayList<>(actuels)));
//        }
//
//        // Si on est au bout de la liste, on arrête
//        if (index >= crashes.size()) return;
//
//        // Option 1 : On prend la ligne actuelle
//        Crash crash = crashes.get(index);
//        actuels.add(crash.getCrashCode() + " (" + crash.getAmount() + "K)"); // Adapte le format ici
//        genererCombinaisons(crashes, actuels, index + 1, sommeActuelle + crash.getAmount(), maxLignes, resultats);
//
//        // Option 2 : On ne prend pas la ligne (Backtracking)
//        actuels.remove(actuels.size() - 1);
//        genererCombinaisons(crashes, actuels, index + 1, sommeActuelle, maxLignes, resultats);
//    }

//    @Override
//    public Mono<CrashSumByStatusResponse> getSumByStatus(CrashSumQuery query) {
//        return crashRepository.findByPharmacyCodeAndStatus(query.pharmacyCode(), query.status())
//                .collectList()
//                .map(crashes -> {
//                    double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
//                    String pharmacyName = crashes.isEmpty() ? null : crashes.get(0).getPharmacyName();
//                    return new CrashSumByStatusResponse(
//                            totalAmount,
//                            query.pharmacyCode(),
//                            pharmacyName,
//                            query.status()
//                    );
//                });
//    }



    private CrashResponse getCrash(Crash crash) {
        return new CrashResponse(
                crash.getCrashId(),
                crash.getCrashCode(),
                crash.getAmount(),
                crash.getUsername(),
                crash.getPharmacyCode(),
                crash.getPharmacyName(),
                crash.getMotif(),
                crash.getStatus(),
                crash.getLogCreatedAt(),
                crash.getLogCreatedDate(),
                crash.getLogCreatedMonth(),
                crash.getLogCreatedYear()
        );
    }
}
