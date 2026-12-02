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
import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import com.smu.league.feign.cmd.CrashCreatedCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.STATUS;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.core.payload.CrashPayload;
import com.smu.league.crash.query.api.handler.CrashEventHandler;
import com.smu.league.crash.query.api.repository.CrashRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.List;
import java.util.UUID;


@Component
@RequiredArgsConstructor
@Slf4j
public class CrashEventHandlerImpl implements CrashEventHandler {
    private final CrashRepository crashRepository;
    private final CrashPayload crashPayload;
    private final R2dbcEntityTemplate template;
    private final ClosurePayload closurePayload;
    private final BankAccountDepositPayload bankAccountDepositPayload;
    private final BankAccountDepositRepository bankAccountDepositRepository;
    private final BankAccountEventHandler bankAccountEventHandler;
    private final BankAccountWithdrawPayload bankAccountWithdrawPayload;
    private final BankAccountWithdrawRepository bankAccountWithdrawRepository;

    @Override
    public Mono<ResponseEntity<Void>> create(CrashCreatedCommand command) {
        return crashPayload.getCode()
                .flatMap(code -> {
                    Crash crash = Crash.builder()
                            .crashId(UUID.randomUUID().toString())
                            .crashCode(code)
                            .motif(command.motif())
                            .amount(command.amount())
                            .pharmacyCode(command.pharmacyCode())
                            .pharmacyName(command.pharmacyName())
                            .username(command.username())
                            .status(STATUS.INVALID.getCode())
                            .logCreatedAt(LOGCREATED.AT())
                            .logCreatedDate(LOGCREATED.DATE())
                            .logCreatedMonth(LOGCREATED.MONTH())
                            .logCreatedYear(LOGCREATED.YEAR())
                            .build();

                    return template.insert(crash);
                })
                .doOnNext(saved -> log.info("Crash created: {}", saved.getCrashId()))
                .thenReturn(ResponseEntity.ok().build());
    }


    @Override
    public Mono<Crash> close(CrashClosedCommand command) {
        try {
            Date inputDate = java.sql.Date.valueOf(command.dates());
            Date now = new Date();
            if (inputDate.after(now)) {return Mono.error(new IllegalArgumentException("La date ne peut pas être dans le futur"));}
            return crashRepository.findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus(
                            command.dates(), command.username(), command.pharmacyCode(), STATUS.INVALID.getCode())
                    .collectList()
                    .flatMap(crashes -> {
                        if (crashes.isEmpty()) {return Mono.error(new IllegalArgumentException("Aucune cloture necessaire pour cette date et en cette pharmacie."));}
                        double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                        return Flux.fromIterable(crashes)
                                .flatMap(crash -> {
                                    crash.setPharmacyName(command.pharmacyName());
                                    crash.setPharmacyCode(command.pharmacyCode());
                                    crash.setUsername(command.username());
                                    crash.setStatus(STATUS.VALID.getCode());
                                    return crashRepository.save(crash);
                                })
                                .collectList()
                                .flatMap(savedCrashes -> closurePayload.getCode().flatMap(code -> {
                                    double physicalAmount = command.physicalAmount();
                                    double perte = totalAmount < physicalAmount ? (physicalAmount - totalAmount) : 0;
                                    double excess = totalAmount > physicalAmount ? (totalAmount - physicalAmount) : 0;

                                    Closure closure = Closure.builder()
                                            .closureId(UUID.randomUUID().toString())
                                            .closureCode(code)
                                            .issuedAt(command.dates()) // Si issuedAt attend une String, ça marche. Sinon, met inputDate.
                                            .username(command.username())
                                            .physicalAmount(physicalAmount)
                                            .perte(perte)
                                            .amount(totalAmount)
                                            .excess(excess)
                                            .pharmacyCode(command.pharmacyCode())
                                            .pharmacyName(command.pharmacyName())
                                            .status(STATUS.VALID.getCode())
                                            .logCreatedAt(LOGCREATED.AT())
                                            .logCreatedDate(LOGCREATED.DATE())
                                            .logCreatedMonth(LOGCREATED.MONTH())
                                            .logCreatedYear(LOGCREATED.YEAR())
                                            .build();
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
        return crashRepository.findByPharmacyCode(command.pharmacyCode())
                .flatMap(crash -> {
                    if (crash.getAmount() < command.amount()) {
                        return Mono.error(new IllegalArgumentException("Montant insuffisant dans la caisse. Disponible : " + crash.getAmount()));
                    }
                    crash.setAmount(crash.getAmount() - command.amount());
                    return crashRepository.save(crash);
                })
                .switchIfEmpty(Mono.error(new IllegalArgumentException("La pharmacie n'existe pas.")))
                .doOnSuccess(saved -> log.info("Retrait en caisse effectué pour la pharmacie {}, montant : {}", command.pharmacyCode(), command.amount()))
                .doOnError(err -> log.error("Erreur lors du retrait en caisse : {}", err.getMessage()));
    }

    @Override
    public Mono<Crash> depositInCrash(BankAccountWithdrawCreatedCommand command) {
        return crashRepository.findByPharmacyCode(command.pharmacyCode())
                .flatMap(crash -> {
                    crash.setAmount(crash.getAmount() + command.amount());
                    return crashRepository.save(crash);
                })
                .switchIfEmpty(Mono.error(new IllegalArgumentException("La pharmacie n'existe pas.")))
                .doOnSuccess(saved -> log.info("Dépôt en caisse effectué pour la pharmacie {}", command.pharmacyCode()))
                .doOnError(err -> log.error("Erreur lors du dépôt en caisse : {}", err.getMessage()));
    }

























    @Override
    public Mono<Crash> deposit(BankAccountDepositCreatedCommand command) {
        return crashRepository.findByPharmacyCodeAndStatus(command.pharmacyCode(), STATUS.VALID.getCode())
                .collectList()
                .flatMap(crashes -> {
                    if (crashes.isEmpty()) {
                        return Mono.error(new IllegalArgumentException("Aucun crash trouvé pour cette pharmacie."));
                    }
                    double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                    if (command.amount() <= 0) {
                        return Mono.error(new IllegalArgumentException("Le montant du dépôt doit être supérieur à zéro."));
                    }
                    if (totalAmount < command.amount()) {
                        return Mono.error(new IllegalArgumentException("Montant insuffisant. Total disponible : " + totalAmount));
                    }
                    // je veux le changement de status en crash si toutes les conditions sont remplis mais en respectant ma structure


                    return bankAccountEventHandler.updateAmount(command.accountNo(), command.amount())
                            .flatMap(updatedAccount -> bankAccountDepositPayload.getCode().flatMap(code -> {
                                BankAccountDeposit bankAccountDeposit = BankAccountDeposit.builder()
                                        .bankAccountDepositId(UUID.randomUUID().toString())
                                        .bankAccountDepositCode(code)
                                        .motif("DEPOT")
                                        .accountNo(command.accountNo())
                                        .ownerFullname(command.ownerFullname())
                                        .amount(command.amount())
                                        .username(command.username())
                                        .issuedAt(command.issuedAt())
                                        .transactionNo(command.transactionNo())
                                        .status(STATUS.ENABLE.getCode())
                                        .logCreatedAt(LOGCREATED.AT())
                                        .logCreatedDate(LOGCREATED.DATE())
                                        .logCreatedMonth(LOGCREATED.MONTH())
                                        .logCreatedYear(LOGCREATED.YEAR())
                                        .build();

                                return template.insert(bankAccountDeposit)
                                        .flatMap(savedDeposit -> {
                                            log.info("Dépôt {} effectué et compte {} mis à jour.",
                                                    savedDeposit.getBankAccountDepositCode(), updatedAccount.getBankAccountCode());

//                                            return crashRepository.findByPharmacyCodeAndStatus(command.pharmacyCode(), STATUS.VALID.getCode())

                                        })
                                        .thenReturn(crashes.get(0));
                            }))
                            .onErrorResume(e -> {
                                log.error("Échec du dépôt : {}", e.getMessage());
                                return Mono.error(new IllegalArgumentException("Échec du dépôt : " + e.getMessage()));
                            });
                })
                .doOnError(err -> log.error("Erreur globale lors du dépôt : {}", err.getMessage()));
    }

























    @Override
    public Mono<Crash> withdraw(BankAccountWithdrawCreatedCommand command) {
        return crashRepository.findByPharmacyCodeAndStatus(command.pharmacyCode(), STATUS.VALID.getCode())
                .collectList()
                .flatMap(crashes -> {
                    if (crashes.isEmpty()) {
                        return Mono.error(new IllegalArgumentException("Aucun crash trouvé pour cette pharmacie."));
                    }
                    if (command.amount() <= 0) {
                        return Mono.error(new IllegalArgumentException("Le montant du retrait doit être supérieur à zéro."));
                    }
                    return bankAccountEventHandler.updateAmount(command.accountNo(), command.amount())
                            .flatMap(updatedAccount -> bankAccountWithdrawPayload.getCode().flatMap(code -> {
                                BankAccountWithdraw bankAccountWithdraw = BankAccountWithdraw.builder()
                                        .bankAccountWithdrawId(UUID.randomUUID().toString())
                                        .bankAccountWithdrawCode(code)
                                        .motif("RETRAIT")
                                        .accountNo(command.accountNo())
                                        .ownerFullname(command.ownerFullname())
                                        .amount(command.amount())
                                        .pharmacyCode(command.pharmacyCode())
                                        .pharmacyName(command.pharmacyName())
                                        .username(command.username())
                                        .issuedAt(command.issued())
                                        .transactionNo(command.transactionNo())
                                        .status(STATUS.ENABLE.getCode())
                                        .logCreatedAt(LOGCREATED.AT())
                                        .logCreatedDate(LOGCREATED.DATE())
                                        .logCreatedMonth(LOGCREATED.MONTH())
                                        .logCreatedYear(LOGCREATED.YEAR())
                                        .build();

                                return template.insert(bankAccountWithdraw)
                                        .flatMap(savedWithdraw -> {
                                            log.info("Retrait {} effectué et compte {} mis à jour.",
                                                    savedWithdraw.getBankAccountWithdrawCode(), updatedAccount.getBankAccountCode());
                                            return increaseCrashAmount(crashes, command.amount());
                                        })
                                        .thenReturn(crashes.get(0));
                            }))
                            .onErrorResume(e -> {
                                log.error("Échec du retrait : {}", e.getMessage());
                                return Mono.error(new IllegalArgumentException("Échec du retrait : " + e.getMessage()));
                            });
                })
                .doOnError(err -> log.error("Erreur globale lors du retrait : {}", err.getMessage()));
    }

//    private Mono<Void> reduceCrashAmount(List<Crash> crashes, double amountToDeduct) {
//        double[] remaining = {amountToDeduct};
//        return Flux.fromIterable(crashes)
//                .flatMap(crash -> {
//                    if (remaining[0] <= 0) {
//                        return Mono.error(new IllegalArgumentException("Impossible"));
//                    }
//                    if (crash.getAmount() <= remaining[0]) {
//                        remaining[0] -= crash.getAmount();
//                        crash.setAmount(0);
//                        crash.setStatus(STATUS.DEPOSITED.getCode());
//                        return crashRepository.save(crash);
//                    } else {
//                        crash.setAmount(crash.getAmount() - remaining[0]);
//                        remaining[0] = 0;
//                        return crashRepository.save(crash);
//                    }
//                })
//                .then()
//                .doOnSuccess(v -> log.info("Réduction de l'encaisse terminée. Montant déduit : {}", amountToDeduct))
//                .doOnError(e -> log.error("Erreur lors de la réduction de l'encaisse : {}", e.getMessage()));
//    }

    private Mono<Void> increaseCrashAmount(List<Crash> crashes, double amountToAdd) {
        double[] remaining = {amountToAdd};
        return Flux.fromIterable(crashes)
                .flatMap(crash -> {
                    if (remaining[0] <= 0) {
                        return Mono.empty();
                    }
                    crash.setAmount(crash.getAmount() + remaining[0]);
                    remaining[0] = 0;
                    crash.setStatus(STATUS.VALID.getCode());
                    return crashRepository.save(crash);
                })
                .then()
                .doOnSuccess(v -> log.info("Augmentation de l'encaisse terminée. Montant ajouté : {}", amountToAdd))
                .doOnError(e -> log.error("Erreur lors de l'augmentation de l'encaisse : {}", e.getMessage()));
    }

}
