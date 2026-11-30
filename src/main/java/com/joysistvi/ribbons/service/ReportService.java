package com.joysistvi.ribbons.service;

import java.math.BigDecimal;
import java.util.Map;

public interface ReportService {

    Map<String, BigDecimal> getMonthlyRevenue();

    Map<String, BigDecimal> getPaymentTotalsByType();

    BigDecimal getDepositsHeld();

    Map<String, Integer> getRentalStatusSummary();

    Map<String, Integer> getItemStatusSummary();

    Map<String, Integer> getTopRentedItems();
}