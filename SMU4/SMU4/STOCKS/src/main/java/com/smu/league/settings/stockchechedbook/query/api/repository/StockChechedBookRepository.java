package com.smu.league.settings.stockchechedbook.query.api.repository;

import com.smu.league.settings.stockchechedbook.core.model.StockChechedBook;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface StockChechedBookRepository extends R2dbcRepository<StockChechedBook, String> {

    Mono<Boolean> existsByShelfCodeAndPharmaCode(@Param("shelfCode") String shelfCode, @Param("pharmaCode") String pharmaCode);

    Mono<StockChechedBook> findByShelfCodeAndPharmaCode(@Param("shelfCode") String shelfCode, @Param("pharmaCode") String pharmaCode);

    Mono<StockChechedBook> findByStockChechedBookCode(@Param("code") String code);

    @Query("SELECT * FROM stock_checked_books ORDER BY stock_checked_book_code DESC")
    Flux<StockChechedBook> findByCodeDesc();

    @Query("SELECT * FROM stock_checked_books " +
           "WHERE (:createdDate IS NULL OR created_date = :createdDate) " +
           "AND (:pharmaCode IS NULL OR pharma_code = :pharmaCode) " +
           "AND (:username IS NULL OR username = :username) " +
           "AND (:qtyStatus IS NULL OR qty_status = :qtyStatus) " +
           "ORDER BY created_at DESC")
    Flux<StockChechedBook> findByFilters(
            @Param("createdDate") String createdDate,
            @Param("pharmaCode") String pharmaCode,
            @Param("username") String username,
            @Param("qtyStatus") String qtyStatus
    );

    @Query("SELECT EXISTS(SELECT 1 FROM stock_checked_books " +
           "WHERE shelf_code = :shelfCode " +
           "AND pharma_code = :pharmaCode " +
           "AND EXTRACT(YEAR FROM created_at) = EXTRACT(YEAR FROM CURRENT_DATE) " +
           "AND EXTRACT(WEEK FROM created_at) = EXTRACT(WEEK FROM CURRENT_DATE))")
    Mono<Boolean> existsByShelfCodeAndPharmaCodeInCurrentWeek(
            @Param("shelfCode") String shelfCode,
            @Param("pharmaCode") String pharmaCode
    );
}
