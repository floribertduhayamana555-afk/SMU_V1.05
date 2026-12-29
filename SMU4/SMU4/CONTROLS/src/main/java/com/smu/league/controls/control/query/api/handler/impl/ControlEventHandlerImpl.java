package com.smu.league.controls.control.query.api.handler.impl;

import com.smu.league.controls.control.query.api.dto.LookupControlResponse;
import com.smu.league.controls.control.query.api.response.ControlResponse;
import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.cmd.UpdateStatusCommand;
import com.smu.league.feign.common.CONTROL_TYPE;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.controls.control.cmd.api.command.ControlCreatedCommand;
import com.smu.league.controls.control.cmd.api.command.ControlUpdatedCommand;
import com.smu.league.controls.control.core.model.Control;
import com.smu.league.controls.control.core.payload.ControlPayload;
import com.smu.league.controls.control.query.api.handler.ControlEventHandler;
import com.smu.league.controls.control.query.api.repository.ControlRepository;
import com.smu.league.feign.query.dto.LookupBankAccountDepositAnalyseResponse;
import com.smu.league.feign.query.dto.LookupBankAccountWithdrawAnalyseResponse;
import com.smu.league.feign.query.dto.LookupClosureAnalyseResponse;
import com.smu.league.feign.query.dto.LookupCrashAnalyseResponse;
import com.smu.league.feign.query.dto.LookupExpenseAnalyseResponse;
import com.smu.league.feign.query.dto.LookupPurchaseAnalyseResponse;
import com.smu.league.feign.query.dto.LookupSaleAnalyseResponse;
import com.smu.league.feign.query.dto.LookupStockAnalyseResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByBankAccountDepositAnalysisQuery;
import com.smu.league.feign.query.query.GetByBankAccountWithdrawAnalysisQuery;
import com.smu.league.feign.query.query.GetByClosureAnalysisQuery;
import com.smu.league.feign.query.query.GetByCrashAnalysisQuery;
import com.smu.league.feign.query.query.GetByPurchaseAnalysisQuery;
import com.smu.league.feign.query.query.GetBySaleAnalysisQuery;
import com.smu.league.feign.query.query.GetByStockAnalysisQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ControlEventHandlerImpl implements ControlEventHandler {
    private final ControlRepository controlRepository;
    private final ControlPayload controlPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<LookupControlResponse> create(ControlCreatedCommand command) {
        log.info("=== DÉB" +
            "UT CRÉATION CONTROL ===");
        log.info("Command received: pharmacyCode={}, periodStart={}, periodEnd={}", command.pharmacyCode(), command.periodStart(), command.periodEnd());

        return controlPayload.getCode()
                .doOnNext(code -> log.info("Control code generated: {}", code))
                .flatMap(code -> {
                    String periodMonth = generateMonthList(command.periodStart(), command.periodEnd());
                    String periodYear = generateYearList(command.periodStart(), command.periodEnd());
                    log.info("Period generated: month={}, year={}", periodMonth, periodYear);

                    log.info("Fetching expense data...");
                    Mono<LookupExpenseAnalyseResponse> expenseData = feignPayload.retreiveExpenseAnalysisData(new GetByAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd()))
                            .doOnSuccess(resp -> log.info("Expense data received: success={}", resp != null ? resp.success() : "null"))
                            .doOnError(e -> log.error("Error fetching expense data: {}", e.getMessage()));

                    log.info("Fetching purchase data...");
                    Mono<LookupPurchaseAnalyseResponse> purchaseData = feignPayload.retreivePurchaseAnalysisData(new GetByPurchaseAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd()))
                            .doOnSuccess(resp -> log.info("Purchase data received: success={}", resp != null ? resp.success() : "null"))
                            .doOnError(e -> log.error("Error fetching purchase data: {}", e.getMessage()));

                    log.info("Fetching sale data...");
                    Mono<LookupSaleAnalyseResponse> saleData = feignPayload.retreiveSaleAnalysisData(new GetBySaleAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd()))
                            .doOnSuccess(resp -> log.info("Sale data received: success={}", resp != null ? resp.success() : "null"))
                            .doOnError(e -> log.error("Error fetching sale data: {}", e.getMessage()));

                    log.info("Fetching stock data...");
                    Mono<LookupStockAnalyseResponse> stockData = feignPayload.retreiveStockAnalysisData(new GetByStockAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd()))
                            .doOnSuccess(resp -> log.info("Stock data received: success={}", resp != null ? resp.success() : "null"))
                            .doOnError(e -> log.error("Error fetching stock data: {}", e.getMessage()));

                    log.info("Fetching closure data...");
                    Mono<LookupClosureAnalyseResponse> closureData = feignPayload.retreiveClosureAnalysisData(new GetByClosureAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd())).doOnSuccess(resp -> log.info("Closure data received: success={}", resp != null ? resp.success() : "null")).doOnError(e -> log.error("Error fetching closure data: {}", e.getMessage()));

                    log.info("Fetching crash data...");
                    Mono<LookupCrashAnalyseResponse> crashData = feignPayload.retreiveCrashAnalysisData(new GetByCrashAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd()))
                            .doOnSuccess(resp -> log.info("Crash data received: success={}", resp != null ? resp.success() : "null"))
                            .doOnError(e -> log.error("Error fetching crash data: {}", e.getMessage()));

                    log.info("Fetching bank deposit data...");
                    Mono<LookupBankAccountDepositAnalyseResponse> depositData = feignPayload.retreiveBankAccountDepositAnalysisData(new GetByBankAccountDepositAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd()))
                            .doOnSuccess(resp -> log.info("Bank deposit data received: success={}", resp != null ? resp.success() : "null"))
                            .doOnError(e -> log.error("Error fetching bank deposit data: {}", e.getMessage()));

                    log.info("Fetching bank withdraw data...");
                    Mono<LookupBankAccountWithdrawAnalyseResponse> withdrawData = feignPayload.retreiveBankAccountWithdrawAnalysisData(new GetByBankAccountWithdrawAnalysisQuery(STATUS.ENABLE.getCode(), command.userName(), command.pharmacyCode(), command.periodStart(), command.periodEnd()))
                            .doOnSuccess(resp -> log.info("Bank withdraw data received: success={}", resp != null ? resp.success() : "null"))
                            .doOnError(e -> log.error("Error fetching bank withdraw data: {}", e.getMessage()));

                    return Mono.zip(expenseData, purchaseData, saleData, stockData, closureData, crashData, depositData, withdrawData)
                            .doOnSuccess(tuple -> log.info("All data fetched successfully"))
                            .doOnError(e -> log.error("Error fetching data: {}", e.getMessage()))
                            .map(tuple -> {
                                log.info("=== EXTRACTION DES DONNÉES ===");
                                LookupExpenseAnalyseResponse expenseResp = tuple.getT1();
                                LookupPurchaseAnalyseResponse purchaseResp = tuple.getT2();
                                LookupSaleAnalyseResponse saleResp = tuple.getT3();
                                LookupStockAnalyseResponse stockResp = tuple.getT4();
                                LookupClosureAnalyseResponse closureResp = tuple.getT5();
                                LookupCrashAnalyseResponse crashResp = tuple.getT6();
                                LookupBankAccountDepositAnalyseResponse depositResp = tuple.getT7();
                                LookupBankAccountWithdrawAnalyseResponse withdrawResp = tuple.getT8();

                                // Extract expense data
                                double totalExpenseAmount = expenseResp.expenseAnalyseResponse() != null && expenseResp.expenseAnalyseResponse().globalKpi() != null ? expenseResp.expenseAnalyseResponse().globalKpi().maxamount() : 0.0;
                                double totalExpMaxQty = expenseResp.expenseAnalyseResponse() != null && expenseResp.expenseAnalyseResponse().globalKpi() != null && expenseResp.expenseAnalyseResponse().globalKpi().totalexpenses() != null ? Double.parseDouble(expenseResp.expenseAnalyseResponse().globalKpi().totalexpenses()) : 0.0;

                                // Extract purchase data
                                double totalPurchaseAmount = purchaseResp.purchaseAnalyseResponse() != null &&
                                        purchaseResp.purchaseAnalyseResponse().globalKpi() != null ?
                                        purchaseResp.purchaseAnalyseResponse().globalKpi().totalamount() : 0.0;
                                double totalPurchaseCount = purchaseResp.purchaseAnalyseResponse() != null && purchaseResp.purchaseAnalyseResponse().globalKpi() != null && purchaseResp.purchaseAnalyseResponse().globalKpi().totallines() != null ? Double.parseDouble(purchaseResp.purchaseAnalyseResponse().globalKpi().totallines()) : 0.0;
                                double totalPurchasePaid = 0.0;
                                double totalPurchaseDue = 0.0;

                                // Extract sale data
                                double totalSaleAmount = saleResp.saleAnalyseResponse() != null && saleResp.saleAnalyseResponse().globalKpi() != null ? saleResp.saleAnalyseResponse().globalKpi().totalamount() : 0.0;
                                double totalSaleCount = saleResp.saleAnalyseResponse() != null && saleResp.saleAnalyseResponse().globalKpi() != null && saleResp.saleAnalyseResponse().globalKpi().totalinvoices() != null ? Double.parseDouble(saleResp.saleAnalyseResponse().globalKpi().totalinvoices()) : 0.0;
                                double totalSalePaid = 0.0;
                                double totalSaleDue = 0.0;

                                // Extract stock data
                                double totalStockValue = stockResp.stockAnalyseResponse() != null && stockResp.stockAnalyseResponse().globalKpi() != null ? stockResp.stockAnalyseResponse().globalKpi().totalamount() : 0.0;
                                double totalStockQuantity = stockResp.stockAnalyseResponse() != null && stockResp.stockAnalyseResponse().globalKpi() != null ? stockResp.stockAnalyseResponse().globalKpi().totalquantity() : 0.0;
                                double stockAlertCount = 0.0;
                                double expiredDrugCount = 0.0;
                                double nearExpiryDrugCount = 0.0;

                                // Extract closure data for finance
                                double totalDepositAmount = depositResp.bankAccountDepositAnalyseResponse() != null && depositResp.bankAccountDepositAnalyseResponse().globalKpi() != null ? depositResp.bankAccountDepositAnalyseResponse().globalKpi().totalamount() : 0.0;
                                double totalWithdrawAmount = withdrawResp.bankAccountWithdrawAnalyseResponse() != null && withdrawResp.bankAccountWithdrawAnalyseResponse().globalKpi() != null ? withdrawResp.bankAccountWithdrawAnalyseResponse().globalKpi().totalamount() : 0.0;
                                double cashBalance = closureResp.closureAnalyseResponse() != null && closureResp.closureAnalyseResponse().globalKpi() != null ? closureResp.closureAnalyseResponse().globalKpi().totalphysicalamount() : 0.0;
                                double bankBalance = 0.0;

                                // Extract crash data for results
                                double lossAmount = crashResp.crashAnalyseResponse() != null && crashResp.crashAnalyseResponse().globalKpi() != null ? crashResp.crashAnalyseResponse().globalKpi().totalamount() : 0.0;
                                double incidentCount = crashResp.crashAnalyseResponse() != null && crashResp.crashAnalyseResponse().globalKpi() != null && crashResp.crashAnalyseResponse().globalKpi().totalcrashes() != null ? Double.parseDouble(crashResp.crashAnalyseResponse().globalKpi().totalcrashes()) : 0.0;
                                double crashCount = incidentCount;

                                // Calculate results
                                double grossMargin = totalSaleAmount - totalPurchaseAmount;
                                double netResult = grossMargin - totalExpenseAmount;

                                log.info("Expense Amount: {}, Qty: {}", totalExpenseAmount, totalExpMaxQty);
                                log.info("Purchase Amount: {}, Count: {}", totalPurchaseAmount, totalPurchaseCount);
                                log.info("Sale Amount: {}, Count: {}", totalSaleAmount, totalSaleCount);
                                log.info("Stock Value: {}, Qty: {}", totalStockValue, totalStockQuantity);
                                log.info("Cash Balance: {}", cashBalance);
                                log.info("Gross Margin: {}, Net Result: {}", grossMargin, netResult);

                                log.info("=== CONSTRUCTION DU CONTROL ===");
                                Control control = Control.builder().controlId(UUID.randomUUID().toString()).controlCode(code).controlName("CONTROL:" + LOGCREATED.AT() + command.pharmacyName()).controlType(CONTROL_TYPE.MONTHLY.getCode()).controlStatus("VALIDATED").periodMonth(periodMonth).periodYear(periodYear).periodStart(command.periodStart()).periodEnd(command.periodEnd())
                                        // Référentiels
                                        .pharmacyCode(command.pharmacyCode()).pharmacyName(command.pharmacyName()).userName(command.userName())
                                        // Achats provenant en analyse
                                        .totalPurchaseAmount(totalPurchaseAmount).totalPurchaseCount(totalPurchaseCount).totalPurchasePaid(totalPurchasePaid).totalPurchaseDue(totalPurchaseDue)
                                        // Ventes
                                        .totalSaleAmount(totalSaleAmount).totalSaleCount(totalSaleCount).totalSalePaid(totalSalePaid).totalSaleDue(totalSaleDue)
                                        // Stock
                                        .totalStockValue(totalStockValue).totalStockQuantity(totalStockQuantity).stockAlertCount(stockAlertCount).expiredDrugCount(expiredDrugCount).nearExpiryDrugCount(nearExpiryDrugCount)
                                        // Finances
                                        .totalDepositAmount(totalDepositAmount).totalWithdrawAmount(totalWithdrawAmount).cashBalance(cashBalance).bankBalance(bankBalance).totalExpenseAmount(totalExpenseAmount).totalExpenseQty(totalExpMaxQty)
                                        // Résultats
                                        .grossMargin(grossMargin).netResult(netResult).lossAmount(lossAmount).incidentCount(incidentCount).crashCount(crashCount)
                                        // Audit
                                        .controlDate(LOGCREATED.AT()).validatedBy(command.userName()).validatedAt(command.pharmacyName()).observation(command.observation()).status(STATUS.ENABLE.getCode()).logCreatedAt(LOGCREATED.AT()).logCreatedDate(LOGCREATED.DATE()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).build();
                                log.info("Control object built: controlId={}", control.getControlId());
                                return control;
                            })
                            .flatMap(control -> {
                                log.info("=== INSERTION EN BASE DE DONNÉES ===");
                                return template.insert(control)
                                        .doOnSuccess(saved -> log.info("Control inserted successfully: {}", saved.getControlId()))
                                        .doOnError(e -> log.error("Error inserting control: {}", e.getMessage()));
                            });
                })
                .doOnNext(saved -> log.info("Control created: {}", saved.getControlId()))
                .doOnError(e -> log.error("Error in create flow: {}", e.getMessage(), e))
                .map(saved -> {
                    ControlResponse controlResponse = new ControlResponse(
                            saved.getControlId(),
                            saved.getControlCode(),
                            saved.getControlName(),
                            saved.getControlType(),
                            saved.getControlStatus(),
                            saved.getPeriodMonth(),
                            saved.getPeriodYear(),
                            saved.getPeriodStart(),
                            saved.getPeriodEnd(),
                            saved.getPharmacyCode(),
                            saved.getPharmacyName(),
                            saved.getUserName(),
                            saved.getTotalPurchaseAmount(),
                            saved.getTotalPurchaseCount(),
                            saved.getTotalPurchasePaid(),
                            saved.getTotalPurchaseDue(),
                            saved.getTotalSaleAmount(),
                            saved.getTotalSaleCount(),
                            saved.getTotalSalePaid(),
                            saved.getTotalSaleDue(),
                            saved.getTotalStockValue(),
                            saved.getTotalStockQuantity(),
                            saved.getStockAlertCount(),
                            saved.getExpiredDrugCount(),
                            saved.getNearExpiryDrugCount(),
                            saved.getTotalExpenseAmount(),
                            saved.getTotalExpenseQty(),
                            saved.getTotalDepositAmount(),
                            saved.getTotalWithdrawAmount(),
                            saved.getCashBalance(),
                            saved.getBankBalance(),
                            saved.getGrossMargin(),
                            saved.getNetResult(),
                            saved.getLossAmount(),
                            saved.getIncidentCount(),
                            saved.getCrashCount(),
                            saved.getControlDate(),
                            saved.getValidatedBy(),
                            saved.getValidatedAt(),
                            saved.getObservation(),
                            saved.getStatus(),
                            saved.getLogCreatedAt(),
                            saved.getLogCreatedDate(),
                            saved.getLogCreatedMonth(),
                            saved.getLogCreatedYear()
                    );
                    return new LookupControlResponse(true, controlResponse);
                });
    }


    @Override
    public Mono<Control> update(ControlUpdatedCommand command) {
        return controlRepository.findByControlCode(command.code()).flatMap(control -> {
            String oldValue = control.getControlName();
            control.setControlName(command.controlName());
            return controlRepository.save(control).flatMap(savedControl -> {
                CreateOperationCommand operationCommand = new CreateOperationCommand(
                        OPERATION_NAMES.UPDATE_CONTROL.getCode(), oldValue, savedControl.getControlName(), LOGCREATED.DATE(), savedControl.getPharmacyCode(), savedControl.getPharmacyName(), savedControl.getUserName());
                return feignPayload.createOperation(operationCommand).thenReturn(savedControl);
            });
        });
    }


    @Override
    public Mono<Control> disable(UpdateStatusCommand command) {
        return controlRepository.findByControlCode(command.code()).flatMap(control -> {
            String oldValue = control.getStatus();
            control.setStatus(STATUS.DISABLE.getCode());
            return controlRepository.save(control).flatMap(savedControl -> {
                CreateOperationCommand operationCommand = new CreateOperationCommand(
                        OPERATION_NAMES.DISABLE_CONTROL.getCode(), oldValue, savedControl.getControlName(), LOGCREATED.DATE(), savedControl.getPharmacyCode(), savedControl.getPharmacyName(), savedControl.getUserName());
                return feignPayload.createOperation(operationCommand).thenReturn(savedControl);
            });
        });
    }



    @Override
    public Mono<Control> enable(UpdateStatusCommand command) {
        return controlRepository.findByControlCode(command.code()).flatMap(control -> {
            String oldValue = control.getStatus();
            control.setStatus(STATUS.ENABLE.getCode());
            return controlRepository.save(control).flatMap(savedControl -> {
                CreateOperationCommand operationCommand = new CreateOperationCommand(
                        OPERATION_NAMES.ENABLE_CONTROL.getCode(), oldValue, savedControl.getControlName(), LOGCREATED.DATE(), savedControl.getPharmacyCode(), savedControl.getPharmacyName(), savedControl.getUserName());
                return feignPayload.createOperation(operationCommand).thenReturn(savedControl);
            });
        });
    }


    @Override
    public Mono<Void> deleteAll() {
        return controlRepository.deleteAll();
    }

    private String generateMonthList(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        YearMonth startMonth = YearMonth.from(startDate);
        YearMonth endMonth = YearMonth.from(endDate);
        long monthsBetween = java.time.temporal.ChronoUnit.MONTHS.between(startMonth, endMonth);
        return java.util.stream.LongStream.rangeClosed(0, monthsBetween).mapToObj(i -> startMonth.plusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM"))).collect(Collectors.joining(","));
    }

    private String generateYearList(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        int startYear = startDate.getYear();
        int endYear = endDate.getYear();
        return java.util.stream.IntStream.rangeClosed(startYear, endYear).mapToObj(String::valueOf).collect(Collectors.joining(","));
    }
}
