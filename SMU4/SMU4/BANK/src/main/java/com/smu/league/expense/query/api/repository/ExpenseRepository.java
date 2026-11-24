package com.smu.league.expense.query.api.repository;

import com.smu.league.expense.core.model.Expense;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ExpenseRepository extends R2dbcRepository<Expense, String> {

    Mono<Expense> findByExpenseCode(@Param("code") String code);

    @Query("SELECT * FROM expenses ORDER BY expense_code DESC")
    Flux<Expense> findByCodeDesc();
}
