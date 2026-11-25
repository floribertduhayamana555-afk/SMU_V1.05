package com.smu.league.invoice.query.api.handler.impl;
import com.smu.league.feign.cmd.UpdateStatusCommand;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.invoice.core.model.Invoice;
import com.smu.league.invoice.query.api.handler.InvoiceEventHandler;
import com.smu.league.invoice.query.api.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceEventHandlerImpl implements InvoiceEventHandler {

    private final InvoiceRepository invoiceRepository;
    @Override
    public Mono<Invoice> disable(UpdateStatusCommand command) {
        return invoiceRepository.findByInvoiceCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Incident", "code", command.code())))
                .flatMap(existing -> {
                    existing.setStatus(STATUS.DISABLE.getCode());
                    return invoiceRepository.save(existing);
                })
                .doOnSuccess(saved -> log.info("Incident enabled: {}", saved.getAmount()))
                .doOnError(err -> log.error("Error updating incident: {}", err.getMessage()));
    }

    @Override
    public Mono<Invoice> enable(UpdateStatusCommand command) {
        return invoiceRepository.findByInvoiceCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Incident", "code", command.code())))
                .flatMap(existing -> {
                    existing.setStatus(STATUS.ENABLE.getCode());
                    return invoiceRepository.save(existing);
                })
                .doOnSuccess(saved -> log.info("Incident enabled: {}", saved.getAmount()))
                .doOnError(err -> log.error("Error updating incident: {}", err.getMessage()));
    }
}
