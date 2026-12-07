package com.smu.league.bankAccountDeposit.query.api.repository;

import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface BankAccountDepositRepository extends R2dbcRepository<BankAccountDeposit, String> {

    Mono<Boolean> existsByTransactionNo(@Param("name") String name);

    Mono<BankAccountDeposit> findByTransactionNo(@Param("name") String name);

    Mono<BankAccountDeposit> findByBankAccountDepositCode(@Param("code") String code);
    @Query("SELECT * FROM bank_account_deposits ORDER BY bank_account_deposit_code DESC")
    Flux<BankAccountDeposit> findByCodeDesc();

    Flux<BankAccountDeposit> findByStatusAndUsernameAndIssuedAtBetween(String status, String username, String startDate, String endDate);
}