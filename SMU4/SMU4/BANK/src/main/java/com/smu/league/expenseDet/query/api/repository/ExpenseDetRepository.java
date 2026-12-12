package com.smu.league.expenseDet.query.api.repository;

import com.smu.league.expenseDet.core.model.ExpenseDet;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ExpenseDetRepository extends R2dbcRepository<ExpenseDet, String> {

    Mono<Boolean> existsByExpenseDetName(@Param("expenseDetName") String expenseDetName);

    Mono<ExpenseDet> findByExpenseDetName(@Param("expenseDetName") String expenseDetName);

    Mono<ExpenseDet> findByExpenseDetCode(@Param("code") String code);

    @Query("SELECT * FROM expense_dets ORDER BY expense_det_code DESC")
    Flux<ExpenseDet> findByCodeDesc();

    Flux<ExpenseDet> findByExpenseCodeIn(java.util.List<String> expenseCodes);
}
