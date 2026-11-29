package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.config.DbConnection;
import com.joysistvi.ribbons.model.EventCategory;
import com.joysistvi.ribbons.model.enums.Gender;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventCategoryRepositoryImpl implements EventCategoryRepository {

    private static final String SELECT_EVENT_CATEGORIES = "SELECT ec.*, e.name AS event_name, c.name AS category_name "
            + "FROM event_categories ec "
            + "JOIN events e ON ec.event_id = e.id "
            + "JOIN categories c ON ec.category_id = c.id ";

    private final DbConnection dbConnection;

    public EventCategoryRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<EventCategory> findAll() {
        List<EventCategory> eventCategories = new ArrayList<>();
        String query = SELECT_EVENT_CATEGORIES + "ORDER BY e.name ASC, ec.gender ASC, c.name ASC";

        try (Connection connection = dbConnection.connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)
        ) {
            while (resultSet.next()) {
                eventCategories.add(mapEventCategory(resultSet));
            }
        } catch (SQLException e) {
            System.out.println("\nRead Event Categories Error: " + e.getMessage());
        }

        return eventCategories;
    }

    @Override
    public List<EventCategory> findByEventId(int eventId) {
        List<EventCategory> eventCategories = new ArrayList<>();
        String query = SELECT_EVENT_CATEGORIES + "WHERE ec.event_id = ? ORDER BY ec.gender ASC, c.name ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, eventId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    eventCategories.add(mapEventCategory(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("\nRead Event Categories Error: " + e.getMessage());
        }

        return eventCategories;
    }

    @Override
    public boolean exists(int eventId, int categoryId, Gender gender) {
        String query = "SELECT 1 FROM event_categories WHERE event_id = ? AND category_id = ? AND gender = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, eventId);
            preparedStatement.setInt(2, categoryId);
            preparedStatement.setString(3, gender.name());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            System.out.println("\nFind Event Category Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean save(EventCategory eventCategory) {
        String query = "INSERT INTO event_categories (event_id, category_id, gender) VALUES (?, ?, ?)";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, eventCategory.getEventId());
            preparedStatement.setInt(2, eventCategory.getCategoryId());
            preparedStatement.setString(3, eventCategory.getGender().name());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("\nCreate Event Category Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int eventId, int categoryId, Gender gender) {
        String query = "DELETE FROM event_categories WHERE event_id = ? AND category_id = ? AND gender = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, eventId);
            preparedStatement.setInt(2, categoryId);
            preparedStatement.setString(3, gender.name());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("\nDelete Event Category Error: " + e.getMessage());
            return false;
        }
    }

    private EventCategory mapEventCategory(ResultSet resultSet) throws SQLException {
        int eventId = resultSet.getInt("event_id");
        int categoryId = resultSet.getInt("category_id");
        Gender gender = Gender.valueOf(resultSet.getString("gender"));

        EventCategory eventCategory = new EventCategory(eventId, categoryId, gender);
        eventCategory.setEventName(resultSet.getString("event_name"));
        eventCategory.setCategoryName(resultSet.getString("category_name"));
        return eventCategory;
    }
}