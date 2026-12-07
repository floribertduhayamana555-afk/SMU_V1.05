package com.smu.league.bankAccountWithdraw.query.api.repository;

import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface BankAccountWithdrawRepository extends R2dbcRepository<BankAccountWithdraw, String> {

    Mono<Boolean> existsByTransactionNo(@Param("name") String name);

    Mono<BankAccountWithdraw> findByTransactionNo(@Param("name") String name);

    Mono<BankAccountWithdraw> findByBankAccountWithdrawCode(@Param("code") String code);
    @Query("SELECT * FROM bank_account_withdraws ORDER BY bank_account_deposit_code DESC")
    Flux<BankAccountWithdraw> findByCodeDesc();

    Flux<BankAccountWithdraw> findByStatusAndUsernameAndRecordDateBetween(String status, String username, String startDate, String endDate);
}