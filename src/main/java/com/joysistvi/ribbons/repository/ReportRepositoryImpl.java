package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.config.DbConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportRepositoryImpl implements ReportRepository {

    private final DbConnection dbConnection;

    public ReportRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public Map<String, BigDecimal> getMonthlyRevenue() {
        String query = "SELECT DATE_FORMAT(paid_at, '%Y-%m') AS month, SUM(amount) AS total "
                + "FROM payments WHERE payment_type IN ('RENTAL_FEE', 'LATE_FEE', 'DAMAGE_FEE') "
                + "GROUP BY month ORDER BY month DESC LIMIT 12";
        return readTotals(query, "month", "Monthly Revenue Error: ");
    }

    @Override
    public Map<String, BigDecimal> getPaymentTotalsByType() {
        String query = "SELECT payment_type, SUM(amount) AS total FROM payments GROUP BY payment_type ORDER BY payment_type";
        return readTotals(query, "payment_type", "Payment Summary Error: ");
    }

    @Override
    public Map<String, Integer> countRentalsByStatus() {
        String query = "SELECT status, COUNT(*) AS total FROM rentals GROUP BY status ORDER BY status";
        return readCounts(query, "status", "Rental Summary Error: ");
    }

    @Override
    public Map<String, Integer> countItemsByStatus() {
        String query = "SELECT status, COUNT(*) AS total FROM items WHERE is_archived = 0 GROUP BY status ORDER BY status";
        return readCounts(query, "status", "Item Summary Error: ");
    }

    @Override
    public Map<String, Integer> findTopRentedItems(int limit) {
        Map<String, Integer> items = new LinkedHashMap<>();
        String query = "SELECT CONCAT(i.sku, ' - ', i.name) AS item, COUNT(*) AS total "
                + "FROM rental_items ri "
                + "JOIN rentals r ON ri.rental_id = r.id "
                + "JOIN items i ON ri.item_id = i.id "
                + "WHERE r.status <> 'CANCELLED' "
                + "GROUP BY i.id, i.sku, i.name ORDER BY total DESC, i.sku ASC LIMIT ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, limit);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    items.put(resultSet.getString("item"), resultSet.getInt("total"));
                }
            }
        } catch (SQLException e) {
            System.out.println("\nTop Rented Items Error: " + e.getMessage());
        }

        return items;
    }

    private Map<String, BigDecimal> readTotals(String query, String labelColumn, String errorLabel) {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();

        try (Connection connection = dbConnection.connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)
        ) {
            while (resultSet.next()) {
                totals.put(resultSet.getString(labelColumn), resultSet.getBigDecimal("total"));
            }
        } catch (SQLException e) {
            System.out.println("\n" + errorLabel + e.getMessage());
        }

        return totals;
    }

    private Map<String, Integer> readCounts(String query, String labelColumn, String errorLabel) {
        Map<String, Integer> counts = new LinkedHashMap<>();

        try (Connection connection = dbConnection.connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)
        ) {
            while (resultSet.next()) {
                counts.put(resultSet.getString(labelColumn), resultSet.getInt("total"));
            }
        } catch (SQLException e) {
            System.out.println("\n" + errorLabel + e.getMessage());
        }

        return counts;
    }
}