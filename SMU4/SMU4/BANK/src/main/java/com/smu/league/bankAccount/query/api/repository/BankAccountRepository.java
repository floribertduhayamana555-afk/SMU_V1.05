package com.smu.league.bankAccount.query.api.repository;

import com.smu.league.bankAccount.core.model.BankAccount;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface BankAccountRepository extends R2dbcRepository<BankAccount, String> {

    Mono<Boolean> existsByBankName(@Param("name") String name);

    Mono<BankAccount> findByBankName(@Param("name") String name);

    Mono<BankAccount> findByBankAccountCode(@Param("code") String code);

    Mono<BankAccount> findByAccountNo(@Param("accountNo") String accountNo);

    @Query("SELECT * FROM bank_accounts ORDER BY bank_account_code DESC")
    Flux<BankAccount> findByCodeDesc();

}