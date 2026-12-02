package com.smu.league.closure.query.api.handler.impl;

import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.query.api.handler.ClosureEventHandler;
import com.smu.league.closure.query.api.repository.ClosureRepository;
import com.smu.league.crash.cmd.api.command.CloseUpdatedCommand;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.query.api.repository.CrashRepository;
import com.smu.league.feign.common.STATUS;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ClosureEventHandlerImpl implements ClosureEventHandler {
    private final ClosureRepository closureRepository;
    private final CrashRepository crashRepository;


    @Override
    public Mono<Closure> update(CloseUpdatedCommand command) {
        try {
            Date inputDate = java.sql.Date.valueOf(command.dates());
            Date now = new Date();
            if (inputDate.after(now)) {
                return Mono.error(new IllegalArgumentException("La date ne peut pas être dans le futur"));
            }
            return crashRepository.findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatusIn(
                            command.dates(), command.username(), command.pharmacyCode(),
                            List.of(STATUS.INVALID.getCode(), STATUS.VALID.getCode()))
                    .collectList()
                    .flatMap(crashes -> {
                        if (crashes.isEmpty()) {
                            return Mono.error(new IllegalArgumentException("Aucun crash trouvé pour cette date et cette pharmacie."));
                        }
                        double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                        return closureRepository.findByClosureCode(command.code())
                                .switchIfEmpty(Mono.error(new IllegalArgumentException("Clôture non trouvée avec le code: " + command.code())))
                                .flatMap(closure -> {
                                    double physicalAmount = command.physicalAmount();
                                    double excess = totalAmount < physicalAmount ? (physicalAmount - totalAmount) : 0;
                                    double perte = totalAmount > physicalAmount ? (totalAmount - physicalAmount) : 0;
                                    closure.setUsername(command.username());
                                    closure.setPhysicalAmount(physicalAmount);




                                    closure.setPerte(perte);




                                    closure.setExcess(excess);
                                    return closureRepository.save(closure);
                                });
                    });
        } catch (IllegalArgumentException e) {
            return Mono.error(new IllegalArgumentException("Format de date invalide. Utilisez yyyy-MM-dd."));
        }
    }
}
