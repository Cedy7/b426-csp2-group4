package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.service.ReportService;

import java.math.BigDecimal;
import java.util.Map;

public class ReportView {

    private final ReportService reportService;

    public ReportView(ReportService reportService) {
        this.reportService = reportService;
    }

    public void handleMenu() {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n=== REPORTS ===");
            System.out.println("1. Monthly Revenue");
            System.out.println("2. Payment Summary");
            System.out.println("3. Rental Status Summary");
            System.out.println("4. Item Status Summary");
            System.out.println("5. Top Rented Items");
            System.out.println("0. Back");

            int choice = ConsoleInput.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> displayMonthlyRevenue();
                case 2 -> displayPaymentSummary();
                case 3 -> displayCounts("Rental Status Summary", "Status", reportService.getRentalStatusSummary());
                case 4 -> displayCounts("Item Status Summary", "Status", reportService.getItemStatusSummary());
                case 5 -> displayCounts("Top Rented Items", "Item", reportService.getTopRentedItems());
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }

            ConsoleInput.pause();
        }
    }

    public void displayMonthlyRevenue() {
        System.out.println("\n----- Monthly Revenue (Rental, Late, and Damage Fees) -----");
        printTotals("Month", reportService.getMonthlyRevenue());
    }

    public void displayPaymentSummary() {
        System.out.println("\n----- Payment Summary -----");
        printTotals("Payment Type", reportService.getPaymentTotalsByType());
        System.out.println("Deposits currently held: " + reportService.getDepositsHeld());
    }

    private void displayCounts(String title, String label, Map<String, Integer> counts) {
        System.out.println("\n----- " + title + " -----");

        if (counts.isEmpty()) {
            System.out.println("No data found.");
            return;
        }

        String border = ConsoleInput.border(40, 7);
        int total = 0;

        System.out.println(border);
        System.out.printf("| %-40s | %7s |%n", label, "Count");
        System.out.println(border);

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            System.out.printf("| %-40s | %7d |%n", ConsoleInput.truncate(entry.getKey(), 40), entry.getValue());
            total += entry.getValue();
        }

        System.out.println(border);
        System.out.printf("| %-40s | %7d |%n", "TOTAL", total);
        System.out.println(border);
    }

    private void printTotals(String label, Map<String, BigDecimal> totals) {
        if (totals.isEmpty()) {
            System.out.println("No data found.");
            return;
        }

        String border = ConsoleInput.border(20, 12);

        System.out.println(border);
        System.out.printf("| %-20s | %12s |%n", label, "Amount");
        System.out.println(border);

        for (Map.Entry<String, BigDecimal> entry : totals.entrySet()) {
            System.out.printf("| %-20s | %12s |%n", entry.getKey(), entry.getValue());
        }

        System.out.println(border);
    }
}