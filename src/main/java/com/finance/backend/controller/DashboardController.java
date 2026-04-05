package com.finance.backend.controller;

import com.finance.backend.dto.response.ApiResponse;
import com.finance.backend.dto.response.DashboardSummaryResponse;
import com.finance.backend.dto.response.FinancialRecordResponse;
import com.finance.backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('ANALYST','ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * GET /api/dashboard/summary
     * Full dashboard summary: totals + categories + monthly + recent.
     */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSummary()));
    }

    /**
     * GET /api/dashboard/category-totals
     * Returns a map of category → total amount.
     */
    @GetMapping("/category-totals")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getCategoryTotals() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getCategoryTotals()));
    }

    /**
     * GET /api/dashboard/monthly-summary
     * Income/expense breakdown by month.
     */
    @GetMapping("/monthly-summary")
    public ResponseEntity<ApiResponse<List<DashboardSummaryResponse.MonthlySummary>>> getMonthlySummary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getMonthlySummary()));
    }

    /**
     * GET /api/dashboard/recent-transactions
     * Last 10 transactions ordered by date descending.
     */
    @GetMapping("/recent-transactions")
    public ResponseEntity<ApiResponse<List<FinancialRecordResponse>>> getRecentTransactions() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getRecentTransactions()));
    }
}
