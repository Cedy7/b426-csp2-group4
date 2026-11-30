package com.joysistvi.ribbons.repository;

import java.math.BigDecimal;
import java.util.Map;

public interface ReportRepository {

    Map<String, BigDecimal> getMonthlyRevenue();

    Map<String, BigDecimal> getPaymentTotalsByType();

    Map<String, Integer> countRentalsByStatus();

    Map<String, Integer> countItemsByStatus();

    Map<String, Integer> findTopRentedItems(int limit);
}