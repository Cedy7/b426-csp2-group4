package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.repository.ReportRepository;

import java.math.BigDecimal;
import java.util.Map;

public class ReportServiceImpl implements ReportService {

    private static final int TOP_ITEMS_LIMIT = 10;

    private final ReportRepository reportRepository;

    public ReportServiceImpl(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Override
    public Map<String, BigDecimal> getMonthlyRevenue() {
        return reportRepository.getMonthlyRevenue();
    }

    @Override
    public Map<String, BigDecimal> getPaymentTotalsByType() {
        return reportRepository.getPaymentTotalsByType();
    }

    @Override
    public BigDecimal getDepositsHeld() {
        Map<String, BigDecimal> totals = reportRepository.getPaymentTotalsByType();
        BigDecimal deposits = totals.getOrDefault("DEPOSIT", BigDecimal.ZERO);
        BigDecimal refunds = totals.getOrDefault("DEPOSIT_REFUND", BigDecimal.ZERO);
        return deposits.subtract(refunds);
    }

    @Override
    public Map<String, Integer> getRentalStatusSummary() {
        return reportRepository.countRentalsByStatus();
    }

    @Override
    public Map<String, Integer> getItemStatusSummary() {
        return reportRepository.countItemsByStatus();
    }

    @Override
    public Map<String, Integer> getTopRentedItems() {
        return reportRepository.findTopRentedItems(TOP_ITEMS_LIMIT);
    }
}