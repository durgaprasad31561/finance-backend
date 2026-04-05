package com.finance.backend.service;

import com.finance.backend.dto.response.DashboardSummaryResponse;
import com.finance.backend.dto.response.FinancialRecordResponse;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final FinancialRecordRepository recordRepository;
    private final FinancialRecordService recordService;

    // ── Full summary ──────────────────────────────────────────────────────────
    public DashboardSummaryResponse getSummary() {
        BigDecimal totalIncome   = getTotalIncome();
        BigDecimal totalExpenses = getTotalExpenses();
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .categoryTotals(getCategoryTotals())
                .monthlySummary(getMonthlySummary())
                .recentTransactions(getRecentTransactions())
                .build();
    }

    // ── Total income ──────────────────────────────────────────────────────────
    public BigDecimal getTotalIncome() {
        return recordRepository.sumByType(TransactionType.INCOME);
    }

    // ── Total expenses ────────────────────────────────────────────────────────
    public BigDecimal getTotalExpenses() {
        return recordRepository.sumByType(TransactionType.EXPENSE);
    }

    // ── Category totals ───────────────────────────────────────────────────────
    public Map<String, BigDecimal> getCategoryTotals() {
        List<Object[]> rows = recordRepository.categoryTotals();
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            result.put((String) row[0], (BigDecimal) row[1]);
        }
        return result;
    }

    // ── Monthly summary ───────────────────────────────────────────────────────
    public List<DashboardSummaryResponse.MonthlySummary> getMonthlySummary() {
        List<Object[]> rows = recordRepository.monthlySummaryRaw();

        // Group by year-month
        Map<String, DashboardSummaryResponse.MonthlySummary> map = new LinkedHashMap<>();

        for (Object[] row : rows) {
            int year  = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            String key = year + "-" + month;
            TransactionType type   = (TransactionType) row[2];
            BigDecimal amount      = (BigDecimal) row[3];

            DashboardSummaryResponse.MonthlySummary ms = map.computeIfAbsent(key, k ->
                    DashboardSummaryResponse.MonthlySummary.builder()
                            .year(year).month(month)
                            .totalIncome(BigDecimal.ZERO)
                            .totalExpenses(BigDecimal.ZERO)
                            .netBalance(BigDecimal.ZERO)
                            .build());

            if (type == TransactionType.INCOME) {
                ms.setTotalIncome(ms.getTotalIncome().add(amount));
            } else {
                ms.setTotalExpenses(ms.getTotalExpenses().add(amount));
            }
            ms.setNetBalance(ms.getTotalIncome().subtract(ms.getTotalExpenses()));
        }

        return new ArrayList<>(map.values());
    }

    // ── Recent transactions ───────────────────────────────────────────────────
    public List<FinancialRecordResponse> getRecentTransactions() {
        return recordRepository.findTop10ByOrderByDateDescCreatedAtDesc()
                .stream()
                .map(recordService::toResponse)
                .toList();
    }
}
