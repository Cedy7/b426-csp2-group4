package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.config.DbConnection;
import com.joysistvi.ribbons.model.Payment;
import com.joysistvi.ribbons.model.enums.PaymentMethod;
import com.joysistvi.ribbons.model.enums.PaymentType;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepositoryImpl implements PaymentRepository {

    private static final String SELECT_PAYMENTS = "SELECT p.*, u.username AS received_by_username "
            + "FROM payments p "
            + "JOIN users u ON p.received_by = u.id ";

    private final DbConnection dbConnection;

    public PaymentRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Payment> findAll() {
        List<Payment> payments = new ArrayList<>();
        String query = SELECT_PAYMENTS + "ORDER BY p.paid_at DESC, p.id DESC";

        try (Connection connection = dbConnection.connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)
        ) {
            while (resultSet.next()) {
                payments.add(mapPayment(resultSet));
            }
        } catch (SQLException e) {
            System.out.println("\nRead Payments Error: " + e.getMessage());
        }

        return payments;
    }

    @Override
    public List<Payment> findByRentalId(int rentalId) {
        List<Payment> payments = new ArrayList<>();
        String query = SELECT_PAYMENTS + "WHERE p.rental_id = ? ORDER BY p.paid_at ASC, p.id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, rentalId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    payments.add(mapPayment(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("\nRead Payments Error: " + e.getMessage());
        }

        return payments;
    }

    @Override
    public BigDecimal getTotalByType(int rentalId, PaymentType paymentType) {
        String query = "SELECT COALESCE(SUM(amount), 0) AS total FROM payments WHERE rental_id = ? AND payment_type = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, rentalId);
            preparedStatement.setString(2, paymentType.name());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal("total");
                }
            }
        } catch (SQLException e) {
            System.out.println("\nRead Payment Total Error: " + e.getMessage());
        }

        return BigDecimal.ZERO;
    }

    @Override
    public boolean save(Payment payment) {
        String query = "INSERT INTO payments (rental_id, received_by, amount, payment_type, payment_method, reference_no) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, payment.getRentalId());
            preparedStatement.setInt(2, payment.getReceivedBy());
            preparedStatement.setBigDecimal(3, payment.getAmount());
            preparedStatement.setString(4, payment.getPaymentType().name());
            preparedStatement.setString(5, payment.getPaymentMethod().name());
            preparedStatement.setString(6, payment.getReferenceNo());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("\nCreate Payment Error: " + e.getMessage());
            return false;
        }
    }

    private Payment mapPayment(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        int rentalId = resultSet.getInt("rental_id");
        int receivedBy = resultSet.getInt("received_by");
        BigDecimal amount = resultSet.getBigDecimal("amount");
        PaymentType paymentType = PaymentType.valueOf(resultSet.getString("payment_type"));
        PaymentMethod paymentMethod = PaymentMethod.valueOf(resultSet.getString("payment_method"));
        String referenceNo = resultSet.getString("reference_no");
        LocalDateTime paidAt = resultSet.getTimestamp("paid_at").toLocalDateTime();

        Payment payment = new Payment(id, rentalId, receivedBy, amount, paymentType, paymentMethod, referenceNo, paidAt);
        payment.setReceivedByUsername(resultSet.getString("received_by_username"));
        return payment;
    }
}