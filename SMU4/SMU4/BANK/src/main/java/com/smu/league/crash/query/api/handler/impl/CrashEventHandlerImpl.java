package com.smu.league.crash.query.api.handler.impl;

import com.smu.league.bankAccount.query.api.handler.BankAccountEventHandler;
import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import com.smu.league.bankAccountDeposit.core.payload.BankAccountDepositPayload;
import com.smu.league.bankAccountDeposit.query.api.repository.BankAccountDepositRepository;
import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawCreatedCommand;
import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import com.smu.league.bankAccountWithdraw.core.payload.BankAccountWithdrawPayload;
import com.smu.league.bankAccountWithdraw.query.api.repository.BankAccountWithdrawRepository;
import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.core.payload.ClosurePayload;
import com.smu.league.closure.query.api.repository.ClosureRepository;
import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import com.smu.league.crash.query.api.response.CrashSumByStatusResponse;
import com.smu.league.feign.cmd.CrashCreatedCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.STATUS;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.core.payload.CrashPayload;
import com.smu.league.crash.query.api.handler.CrashEventHandler;
import com.smu.league.crash.query.api.repository.CrashRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;


@Component
@RequiredArgsConstructor
@Slf4j
public class CrashEventHandlerImpl implements CrashEventHandler {
    private final CrashRepository crashRepository;
    private final CrashPayload crashPayload;
    private final R2dbcEntityTemplate template;
    private final ClosurePayload closurePayload;
    private final ClosureRepository closureRepository;
    private final BankAccountDepositPayload bankAccountDepositPayload;
    private final BankAccountDepositRepository bankAccountDepositRepository;
    private final BankAccountEventHandler bankAccountEventHandler;
    private final BankAccountWithdrawPayload bankAccountWithdrawPayload;
    private final BankAccountWithdrawRepository bankAccountWithdrawRepository;
    private final MessageSource messageSource;

    @Override
    public Mono<ResponseEntity<Void>> create(CrashCreatedCommand command) {
        return crashPayload.getCode().flatMap(code -> {
            Crash crash = Crash.builder().crashId(UUID.randomUUID().toString()).crashCode(code).motif(command.motif()).amount(command.amount()).pharmacyCode(command.pharmacyCode()).pharmacyName(command.pharmacyName()).username(command.username()).status(STATUS.INVALID.getCode()).logCreatedAt(LOGCREATED.AT()).logCreatedDate(LOGCREATED.DATE()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).build();

            return template.insert(crash);
        }).doOnNext(saved -> log.info("Crash created: {}", saved.getCrashId())).thenReturn(ResponseEntity.ok().build());
    }


    @Override
    public Mono<Crash> close(CrashClosedCommand command) {
        try {
            Date inputDate = java.sql.Date.valueOf(command.dates());
            Date now = new Date();
            if (inputDate.after(now)) {
                return Mono.error(new IllegalArgumentException("La date ne peut pas être dans le futur"));
            }
            return crashRepository.findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus(command.dates(), command.username(), command.pharmacyCode(), STATUS.INVALID.getCode()).collectList().flatMap(crashes -> {
                if (crashes.isEmpty()) {
                    return Mono.error(new IllegalArgumentException("Aucune cloture necessaire pour cette date et en cette pharmacie."));
                }
                double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                return Flux.fromIterable(crashes).flatMap(crash -> {
                    crash.setPharmacyName(command.pharmacyName());
                    crash.setPharmacyCode(command.pharmacyCode());
                    crash.setUsername(command.username());
                    crash.setStatus(STATUS.VALID.getCode());
                    return crashRepository.save(crash);
                }).collectList().flatMap(savedCrashes -> closurePayload.getCode().flatMap(code -> {
                    double physicalAmount = command.physicalAmount();
                    double perte = totalAmount < physicalAmount ? (physicalAmount - totalAmount) : 0;
                    double excess = totalAmount > physicalAmount ? (totalAmount - physicalAmount) : 0;

                    Closure closure = Closure.builder().closureId(UUID.randomUUID().toString()).closureCode(code).issuedAt(command.dates()) // Si issuedAt attend une String, ça marche. Sinon, met inputDate.
                            .username(command.username()).physicalAmount(physicalAmount).perte(perte).amount(totalAmount).excess(excess).pharmacyCode(command.pharmacyCode()).pharmacyName(command.pharmacyName()).status(STATUS.VALID.getCode()).logCreatedAt(LOGCREATED.AT()).logCreatedDate(LOGCREATED.DATE()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).build();
                    return template.insert(closure).thenReturn(savedCrashes.get(0));
                }));
            });
        } catch (IllegalArgumentException e) {
            return Mono.error(new IllegalArgumentException("Format de date invalide. Utilisez yyyy-MM-dd."));
        }
    }

    @Override
    public Mono<Crash> withdrawInCrash(BankAccountWithdrawCreatedCommand command) {
        if (command.amount() <= 0) {
            return Mono.error(new IllegalArgumentException("Le montant du retrait doit être supérieur à zéro."));
        }
        return crashRepository.findByPharmacyCode(command.pharmacyCode()).flatMap(crash -> {
            if (crash.getAmount() < command.amount()) {
                return Mono.error(new IllegalArgumentException("Montant insuffisant dans la caisse. Disponible : " + crash.getAmount()));
            }
            crash.setAmount(crash.getAmount() - command.amount());
            return crashRepository.save(crash);
        }).switchIfEmpty(Mono.error(new IllegalArgumentException("La pharmacie n'existe pas."))).doOnSuccess(saved -> log.info("Retrait en caisse effectué pour la pharmacie {}, montant : {}", command.pharmacyCode(), command.amount())).doOnError(err -> log.error("Erreur lors du retrait en caisse : {}", err.getMessage()));
    }

    @Override
    public Mono<Crash> depositInCrash(BankAccountWithdrawCreatedCommand command) {
        return crashRepository.findByPharmacyCode(command.pharmacyCode()).flatMap(crash -> {
            crash.setAmount(crash.getAmount() + command.amount());
            return crashRepository.save(crash);
        }).switchIfEmpty(Mono.error(new IllegalArgumentException("La pharmacie n'existe pas."))).doOnSuccess(saved -> log.info("Dépôt en caisse effectué pour la pharmacie {}", command.pharmacyCode())).doOnError(err -> log.error("Erreur lors du dépôt en caisse : {}", err.getMessage()));
    }


    @Override
    public Mono<Crash> deposit(BankAccountDepositCreatedCommand command) {
        Locale locale = Locale.FRENCH;

        // Récupérer les closures de la pharmacie pour vérifier les ventes et l'excess
        return closureRepository.findByPharmacyCode(command.pharmacyCode()).collectList().flatMap(closures -> {
            // Si aucune closure n'existe, bloquer le dépôt
            if (closures.isEmpty()) {
                String message = messageSource.getMessage("error.no.closure.for.deposit", null, locale);
                log.error("Aucune closure trouvée pour la pharmacie {}. Dépôt bloqué.", command.pharmacyCode());
                return Mono.error(new IllegalArgumentException(message));
            }

            // Calculer le total des ventes et l'excess total
            double totalVentes = closures.stream().mapToDouble(Closure::getAmount).sum();
            double totalExcess = closures.stream().mapToDouble(Closure::getExcess).sum();
            double maxDepotAutorise = totalVentes + totalExcess;

            log.info("Vérification closure - Ventes totales: {}, Excess total: {}, Max dépôt autorisé: {}", totalVentes, totalExcess, maxDepotAutorise);

            // Vérifier si le montant demandé dépasse le maximum autorisé
            if (command.amount() > maxDepotAutorise) {
                String message = messageSource.getMessage("error.exceeds.closure.limit", new Object[]{command.amount(), maxDepotAutorise, totalVentes, totalExcess}, locale);
                log.error("Montant {} dépasse le maximum autorisé de {} (ventes: {} + excess: {})", command.amount(), maxDepotAutorise, totalVentes, totalExcess);
                return Mono.error(new IllegalArgumentException(message));
            }

            return crashRepository.findByPharmacyCodeAndStatus(command.pharmacyCode(), STATUS.VALID.getCode()).collectList().flatMap(crashes -> {
                if (crashes.isEmpty()) {
                    String message = messageSource.getMessage("error.no.crash", null, locale);
                    return Mono.error(new IllegalArgumentException(message));
                }

                double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();

                if (command.amount() <= 0) {
                    String message = messageSource.getMessage("error.invalid.amount", null, locale);
                    return Mono.error(new IllegalArgumentException(message));
                }

                if (totalAmount < command.amount()) {
                    String message = messageSource.getMessage("error.insufficient.amount", new Object[]{totalAmount, crashes.size()}, locale);
                    return Mono.error(new IllegalArgumentException(message));
                }

                // Générer les combinaisons possibles (AUCUNE MODIFICATION EN BASE)
                Map<Double, CrashSumByStatusResponse.RetraitCombination> resultatsMap = new HashMap<>();
                genererCombinaisons(crashes, new ArrayList<>(), 0, 0, 3, resultatsMap);

                // Vérifier si le montant demandé correspond à une combinaison possible (AUCUNE MODIFICATION EN BASE)
                if (!resultatsMap.containsKey(command.amount())) {
                    String message = messageSource.getMessage("error.invalid.combination", new Object[]{command.amount()}, locale);
                    log.error("Montant {} ne correspond à aucune combinaison possible. Combinaisons disponibles : {}", command.amount(), resultatsMap.keySet());
                    return Mono.error(new IllegalArgumentException(message));
                }

                log.info("Montant {} valide - correspond à une combinaison possible", command.amount());

                // === TOUTES LES CONDITIONS SONT REMPLIES - ON PROCÈDE AUX MODIFICATIONS EN BASE ===
                // Mettre à jour le compte bancaire
                return bankAccountEventHandler.updateAmount(command.accountNo(), command.amount()).flatMap(updatedAccount -> bankAccountDepositPayload.getCode().flatMap(code -> {
                    BankAccountDeposit bankAccountDeposit = BankAccountDeposit.builder().bankAccountDepositId(UUID.randomUUID().toString()).bankAccountDepositCode(code).motif("DEPOT").accountNo(command.accountNo()).ownerFullname(command.ownerFullname()).amount(command.amount()).username(command.username()).issuedAt(command.issuedAt()).pharmacyCode(command.pharmacyCode()).pharmacyName(command.pharmacyName()).transactionNo(command.transactionNo()).status(STATUS.ENABLE.getCode()).logCreatedAt(LOGCREATED.AT()).logCreatedDate(LOGCREATED.DATE()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).build();

                    return template.insert(bankAccountDeposit).flatMap(savedDeposit -> {
                        String successMsg = messageSource.getMessage("deposit.success", new Object[]{savedDeposit.getBankAccountDepositCode(), updatedAccount.getBankAccountCode()}, locale);
                        log.info(successMsg);

                        // ✅ APPEL DE LA MÉTHODE AVEC BLOCAGE
                        return reduceCrashAmountAndMarkAsDeposited(crashes, command.amount()).thenReturn(crashes.get(0));
                    });
                })).onErrorResume(e -> {
                    // 🛑 GESTION DE L'ERREUR DE COMBINAISON
                    String message = messageSource.getMessage("error.deposit.failed", new Object[]{e.getMessage()}, locale);
                    log.error(message);
                    return Mono.error(new IllegalArgumentException(message));
                });
            });
        }).doOnError(err -> {
            String message = messageSource.getMessage("error.global.deposit", new Object[]{err.getMessage()}, locale);
            log.error(message);
        });
    }


    // Méthode pour générer les combinaisons possibles de crashes
    private void genererCombinaisons(List<Crash> crashes, List<String> actuels, int index, double sommeActuelle, int maxLignes, Map<Double, CrashSumByStatusResponse.RetraitCombination> resultatsMap) {
        if (actuels.size() > maxLignes) return;

        // Si on a sélectionné au moins une ligne
        if (!actuels.isEmpty()) {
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

    private Mono<Void> reduceCrashAmountAndMarkAsDeposited(List<Crash> crashes, double amountToDeposit) {
        // On trie les lignes de la plus petite à la plus grande pour optimiser le rendu de monnaie
        crashes.sort(Comparator.comparing(Crash::getAmount));

        double remainingAmount = amountToDeposit;
        List<Crash> crashesToUpdate = new ArrayList<>();

        for (Crash crash : crashes) {
            if (remainingAmount <= 0) break; // On a atteint le montant

            double crashAmount = crash.getAmount();

            if (crashAmount <= remainingAmount) {
                // Cette ligne est totalement absorbée par le dépôt
                remainingAmount -= crashAmount;
//                crash.setAmount(0.0);
                crash.setStatus(STATUS.DEPOSITED.getCode()); // Ex: "06"
                crashesToUpdate.add(crash);
            } else {
                // Cette ligne est partiellement utilisée
                crash.setAmount(crashAmount - remainingAmount);
                remainingAmount = 0;
                crashesToUpdate.add(crash);
            }
        }

        // 🛑 LE BLOCAGE ICI : Si à la fin, il reste un montant, c'est qu'aucune combinaison exacte n'a été trouvée
        if (remainingAmount > 0) {
            return Mono.error(new IllegalArgumentException("Impossible de trouver une combinaison exacte de lignes pour ce montant."));
        }

        // Sauvegarde des modifications en base
        return crashRepository.saveAll(crashesToUpdate).then();
    }


    @Override
    public Mono<Crash> withdraw(BankAccountWithdrawCreatedCommand command) {
        return crashRepository.findByPharmacyCodeAndStatus(command.pharmacyCode(), STATUS.VALID.getCode()).collectList().flatMap(crashes -> {
            if (crashes.isEmpty()) {
                return Mono.error(new IllegalArgumentException("Aucun crash trouvé pour cette pharmacie."));
            }
            if (command.amount() <= 0) {
                return Mono.error(new IllegalArgumentException("Le montant du retrait doit être supérieur à zéro."));
            }
            return bankAccountEventHandler.updateAmount(command.accountNo(), command.amount()).flatMap(updatedAccount -> bankAccountWithdrawPayload.getCode().flatMap(code -> {
                BankAccountWithdraw bankAccountWithdraw = BankAccountWithdraw.builder().bankAccountWithdrawId(UUID.randomUUID().toString()).bankAccountWithdrawCode(code).motif("RETRAIT").accountNo(command.accountNo()).ownerFullname(command.ownerFullname()).amount(command.amount()).pharmacyCode(command.pharmacyCode()).pharmacyName(command.pharmacyName()).username(command.username()).issuedAt(command.issued()).transactionNo(command.transactionNo()).status(STATUS.ENABLE.getCode()).logCreatedAt(LOGCREATED.AT()).logCreatedDate(LOGCREATED.DATE()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).build();

                return template.insert(bankAccountWithdraw).flatMap(savedWithdraw -> {
                    log.info("Retrait {} effectué et compte {} mis à jour.", savedWithdraw.getBankAccountWithdrawCode(), updatedAccount.getBankAccountCode());
                    return increaseCrashAmount(crashes, command.amount());
                }).thenReturn(crashes.get(0));
            })).onErrorResume(e -> {
                log.error("Échec du retrait : {}", e.getMessage());
                return Mono.error(new IllegalArgumentException("Échec du retrait : " + e.getMessage()));
            });
        }).doOnError(err -> log.error("Erreur globale lors du retrait : {}", err.getMessage()));
    }


    private Mono<Void> increaseCrashAmount(List<Crash> crashes, double amountToAdd) {
        double[] remaining = {amountToAdd};
        return Flux.fromIterable(crashes).flatMap(crash -> {
            if (remaining[0] <= 0) {
                return Mono.empty();
            }
            crash.setAmount(crash.getAmount() + remaining[0]);
            remaining[0] = 0;
            crash.setStatus(STATUS.VALID.getCode());
            return crashRepository.save(crash);
        }).then().doOnSuccess(v -> log.info("Augmentation de l'encaisse terminée. Montant ajouté : {}", amountToAdd)).doOnError(e -> log.error("Erreur lors de l'augmentation de l'encaisse : {}", e.getMessage()));
    }

}
