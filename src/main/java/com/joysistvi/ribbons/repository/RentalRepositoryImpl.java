package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.config.DbConnection;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.enums.ItemStatus;
import com.joysistvi.ribbons.model.enums.RentalStatus;
import com.joysistvi.ribbons.model.enums.ReturnCondition;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RentalRepositoryImpl implements RentalRepository {

    private static final String SELECT_RENTALS = "SELECT r.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name, "
            + "e.name AS event_name, u.username AS processed_by_username "
            + "FROM rentals r "
            + "JOIN customers c ON r.customer_id = c.id "
            + "JOIN events e ON r.event_id = e.id "
            + "JOIN users u ON r.processed_by = u.id ";

    private final DbConnection dbConnection;

    public RentalRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Rental> findAll() {
        List<Rental> rentals = new ArrayList<>();
        String query = SELECT_RENTALS + "ORDER BY r.id DESC";

        try (Connection connection = dbConnection.connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)
        ) {
            while (resultSet.next()) {
                rentals.add(mapRental(resultSet));
            }
        } catch (SQLException e) {
            System.out.println("\nRead Rentals Error: " + e.getMessage());
        }

        return rentals;
    }

    @Override
    public List<Rental> findByStatus(RentalStatus status) {
        List<Rental> rentals = new ArrayList<>();
        String query = SELECT_RENTALS + "WHERE r.status = ? ORDER BY r.id DESC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, status.name());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    rentals.add(mapRental(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("\nRead Rentals By Status Error: " + e.getMessage());
        }

        return rentals;
    }

    @Override
    public Rental findById(int id) {
        String query = SELECT_RENTALS + "WHERE r.id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRental(resultSet);
                }
            }
        } catch (SQLException e) {
            System.out.println("\nFind Rental Error: " + e.getMessage());
        }

        return null;
    }

    @Override
    public String findLastRentalNoByPrefix(String prefix) {
        String query = "SELECT rental_no FROM rentals WHERE rental_no LIKE ? ORDER BY rental_no DESC LIMIT 1";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, prefix + "%");

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("rental_no");
                }
            }
        } catch (SQLException e) {
            System.out.println("\nFind Last Rental No Error: " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<RentalItem> findItemsByRentalId(int rentalId) {
        List<RentalItem> rentalItems = new ArrayList<>();
        String query = "SELECT ri.*, i.sku, i.name AS item_name "
                + "FROM rental_items ri "
                + "JOIN items i ON ri.item_id = i.id "
                + "WHERE ri.rental_id = ? ORDER BY i.sku ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, rentalId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    rentalItems.add(mapRentalItem(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("\nRead Rental Items Error: " + e.getMessage());
        }

        return rentalItems;
    }

    @Override
    public boolean save(Rental rental, List<RentalItem> rentalItems) {
        String rentalQuery = "INSERT INTO rentals (rental_no, customer_id, event_id, processed_by, event_date, pickup_date, "
                + "due_date, subtotal, deposit_amount, total_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String itemQuery = "INSERT INTO rental_items (rental_id, item_id, unit_price) VALUES (?, ?, ?)";
        String statusQuery = "UPDATE items SET status = ? WHERE id = ? AND status = ?";

        try (Connection connection = dbConnection.connect()) {
            connection.setAutoCommit(false);

            try (PreparedStatement rentalStatement = connection.prepareStatement(rentalQuery, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement itemStatement = connection.prepareStatement(itemQuery);
                 PreparedStatement statusStatement = connection.prepareStatement(statusQuery)
            ) {
                rentalStatement.setString(1, rental.getRentalNo());
                rentalStatement.setInt(2, rental.getCustomerId());
                rentalStatement.setInt(3, rental.getEventId());
                rentalStatement.setInt(4, rental.getProcessedBy());
                rentalStatement.setDate(5, Date.valueOf(rental.getEventDate()));
                rentalStatement.setDate(6, Date.valueOf(rental.getPickupDate()));
                rentalStatement.setDate(7, Date.valueOf(rental.getDueDate()));
                rentalStatement.setBigDecimal(8, rental.getSubtotal());
                rentalStatement.setBigDecimal(9, rental.getDepositAmount());
                rentalStatement.setBigDecimal(10, rental.getTotalAmount());
                rentalStatement.executeUpdate();

                try (ResultSet keys = rentalStatement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        connection.rollback();
                        return false;
                    }
                    rental.setId(keys.getInt(1));
                }

                for (RentalItem rentalItem : rentalItems) {
                    itemStatement.setInt(1, rental.getId());
                    itemStatement.setInt(2, rentalItem.getItemId());
                    itemStatement.setBigDecimal(3, rentalItem.getUnitPrice());
                    itemStatement.executeUpdate();

                    statusStatement.setString(1, ItemStatus.RESERVED.name());
                    statusStatement.setInt(2, rentalItem.getItemId());
                    statusStatement.setString(3, ItemStatus.AVAILABLE.name());

                    if (statusStatement.executeUpdate() == 0) {
                        connection.rollback();
                        System.out.println("\nCreate Rental Error: One of the items is no longer available.");
                        return false;
                    }
                }

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                System.out.println("\nCreate Rental Error: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("\nCreate Rental Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean markAsPickedUp(int id) {
        return changeStatus(id, RentalStatus.RESERVED, RentalStatus.ACTIVE, ItemStatus.RENTED, "Pick-up Rental Error: ");
    }

    @Override
    public boolean cancelById(int id) {
        return changeStatus(id, RentalStatus.RESERVED, RentalStatus.CANCELLED, ItemStatus.AVAILABLE, "Cancel Rental Error: ");
    }

    @Override
    public List<Rental> searchByKeyword(String keyword) {
        List<Rental> rentals = new ArrayList<>();
        String query = SELECT_RENTALS + "WHERE r.rental_no LIKE ? OR c.first_name LIKE ? OR c.last_name LIKE ? "
                + "OR CONCAT(c.first_name, ' ', c.last_name) LIKE ? OR c.phone_number LIKE ? "
                + "ORDER BY r.id DESC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            String pattern = "%" + keyword + "%";
            preparedStatement.setString(1, pattern);
            preparedStatement.setString(2, pattern);
            preparedStatement.setString(3, pattern);
            preparedStatement.setString(4, pattern);
            preparedStatement.setString(5, pattern);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    rentals.add(mapRental(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("\nSearch Rental Error: " + e.getMessage());
        }

        return rentals;
    }

    private boolean changeStatus(int id, RentalStatus fromStatus, RentalStatus toStatus, ItemStatus itemStatus, String errorLabel) {
        String rentalQuery = "UPDATE rentals SET status = ? WHERE id = ? AND status = ?";
        String itemQuery = "UPDATE items SET status = ? WHERE id IN (SELECT item_id FROM rental_items WHERE rental_id = ?)";

        try (Connection connection = dbConnection.connect()) {
            connection.setAutoCommit(false);

            try (PreparedStatement rentalStatement = connection.prepareStatement(rentalQuery);
                 PreparedStatement itemStatement = connection.prepareStatement(itemQuery)
            ) {
                rentalStatement.setString(1, toStatus.name());
                rentalStatement.setInt(2, id);
                rentalStatement.setString(3, fromStatus.name());

                if (rentalStatement.executeUpdate() == 0) {
                    connection.rollback();
                    return false;
                }

                itemStatement.setString(1, itemStatus.name());
                itemStatement.setInt(2, id);
                itemStatement.executeUpdate();

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                System.out.println("\n" + errorLabel + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("\n" + errorLabel + e.getMessage());
            return false;
        }
    }

    private Rental mapRental(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String rentalNo = resultSet.getString("rental_no");
        int customerId = resultSet.getInt("customer_id");
        int eventId = resultSet.getInt("event_id");
        int processedBy = resultSet.getInt("processed_by");
        LocalDate eventDate = resultSet.getDate("event_date").toLocalDate();
        LocalDate pickupDate = resultSet.getDate("pickup_date").toLocalDate();
        LocalDate dueDate = resultSet.getDate("due_date").toLocalDate();
        Date returnDateValue = resultSet.getDate("return_date");
        LocalDate returnDate = returnDateValue == null ? null : returnDateValue.toLocalDate();
        BigDecimal subtotal = resultSet.getBigDecimal("subtotal");
        BigDecimal depositAmount = resultSet.getBigDecimal("deposit_amount");
        BigDecimal lateFee = resultSet.getBigDecimal("late_fee");
        BigDecimal damageTotal = resultSet.getBigDecimal("damage_total");
        BigDecimal totalAmount = resultSet.getBigDecimal("total_amount");
        RentalStatus status = RentalStatus.valueOf(resultSet.getString("status"));

        Rental rental = new Rental(id, rentalNo, customerId, eventId, processedBy, eventDate, pickupDate, dueDate,
                returnDate, subtotal, depositAmount, lateFee, damageTotal, totalAmount, status);
        rental.setCustomerName(resultSet.getString("customer_name"));
        rental.setEventName(resultSet.getString("event_name"));
        rental.setProcessedByUsername(resultSet.getString("processed_by_username"));
        return rental;
    }

    private RentalItem mapRentalItem(ResultSet resultSet) throws SQLException {
        int rentalId = resultSet.getInt("rental_id");
        int itemId = resultSet.getInt("item_id");
        BigDecimal unitPrice = resultSet.getBigDecimal("unit_price");
        String conditionValue = resultSet.getString("return_condition");
        ReturnCondition returnCondition = conditionValue == null ? null : ReturnCondition.valueOf(conditionValue);
        BigDecimal damageFee = resultSet.getBigDecimal("damage_fee");
        String returnNotes = resultSet.getString("return_notes");

        RentalItem rentalItem = new RentalItem(rentalId, itemId, unitPrice, returnCondition, damageFee, returnNotes);
        rentalItem.setSku(resultSet.getString("sku"));
        rentalItem.setItemName(resultSet.getString("item_name"));
        return rentalItem;
    }

    @Override
    public boolean processReturn(Rental rental, List<RentalItem> returnedItems, Map<Integer, ItemStatus> itemStatuses) {
        String rentalQuery = "UPDATE rentals SET return_date = ?, late_fee = ?, damage_total = ?, total_amount = ?, status = ? "
                + "WHERE id = ? AND status = ?";
        String rentalItemQuery = "UPDATE rental_items SET return_condition = ?, damage_fee = ?, return_notes = ? "
                + "WHERE rental_id = ? AND item_id = ?";
        String itemQuery = "UPDATE items SET status = ? WHERE id = ?";

        try (Connection connection = dbConnection.connect()) {
            connection.setAutoCommit(false);

            try (PreparedStatement rentalStatement = connection.prepareStatement(rentalQuery);
                 PreparedStatement rentalItemStatement = connection.prepareStatement(rentalItemQuery);
                 PreparedStatement itemStatement = connection.prepareStatement(itemQuery)
            ) {
                rentalStatement.setDate(1, Date.valueOf(rental.getReturnDate()));
                rentalStatement.setBigDecimal(2, rental.getLateFee());
                rentalStatement.setBigDecimal(3, rental.getDamageTotal());
                rentalStatement.setBigDecimal(4, rental.getTotalAmount());
                rentalStatement.setString(5, rental.getStatus().name());
                rentalStatement.setInt(6, rental.getId());
                rentalStatement.setString(7, RentalStatus.ACTIVE.name());

                if (rentalStatement.executeUpdate() == 0) {
                    connection.rollback();
                    System.out.println("\nReturn Rental Error: Rental is no longer ACTIVE.");
                    return false;
                }

                for (RentalItem rentalItem : returnedItems) {
                    rentalItemStatement.setString(1, rentalItem.getReturnCondition().name());
                    rentalItemStatement.setBigDecimal(2, rentalItem.getDamageFee());
                    rentalItemStatement.setString(3, rentalItem.getReturnNotes());
                    rentalItemStatement.setInt(4, rental.getId());
                    rentalItemStatement.setInt(5, rentalItem.getItemId());
                    rentalItemStatement.executeUpdate();

                    itemStatement.setString(1, itemStatuses.get(rentalItem.getItemId()).name());
                    itemStatement.setInt(2, rentalItem.getItemId());
                    itemStatement.executeUpdate();
                }

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                System.out.println("\nReturn Rental Error: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("\nReturn Rental Error: " + e.getMessage());
            return false;
        }
    }
}