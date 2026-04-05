package com.finance.backend.repository;

import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    // ── Filtering with pagination ──────────────────────────────────────────────
    @Query("""
            SELECT r FROM FinancialRecord r
            WHERE (:type     IS NULL OR r.type     = :type)
              AND (:category IS NULL OR LOWER(r.category) = LOWER(:category))
              AND (:from     IS NULL OR r.date     >= :from)
              AND (:to       IS NULL OR r.date     <= :to)
            """)
    Page<FinancialRecord> findWithFilters(
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    // ── Dashboard aggregates ───────────────────────────────────────────────────
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    @Query("""
            SELECT r.category, COALESCE(SUM(r.amount), 0)
            FROM FinancialRecord r
            GROUP BY r.category
            """)
    List<Object[]> categoryTotals();

    @Query("""
            SELECT YEAR(r.date), MONTH(r.date), r.type, COALESCE(SUM(r.amount), 0)
            FROM FinancialRecord r
            GROUP BY YEAR(r.date), MONTH(r.date), r.type
            ORDER BY YEAR(r.date) DESC, MONTH(r.date) DESC
            """)
    List<Object[]> monthlySummaryRaw();

    // ── Recent transactions ────────────────────────────────────────────────────
    List<FinancialRecord> findTop10ByOrderByDateDescCreatedAtDesc();
}
