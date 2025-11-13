package org.example.repositories.ratings;

import org.example.models.Rating;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.*;

public class RatingRepositoryImpl implements RatingRepository {
    private static final String CREATE_RATINGS_TABLE_QUERY = """
            create table if not exists ratings(
                id bigserial primary key,
                booking_id bigserial references bookings(id),
                rating smallint
            );
            """;

    private static final String ADD_RATING_QUERY = """
            insert into ratings(booking_id, rating)
            values (?, ?);
            """;

    private static final String GET_RATING_BY_BOOKING_ID_QUERY = """
            select * from ratings where booking_id = ?;
            """;

    private static final String GET_RATINGS_BY_USER_ID_QUERY = """
            select r.*
            from ratings r
            left join bookings b on r.booking_id = b.id
            where b.provider_id = ?;
            """;

    private static final String GET_ALL_PROVIDERS_RATINGS_QUERY = """
            select b.provider_id, coalesce(round(avg(r.rating)::numeric, 1), 0) as average_rating
            from ratings r
            left join bookings b on r.booking_id = b.id
            group by b.provider_id;
            """;

    private final String url;
    private final Properties properties;
    public RatingRepositoryImpl() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        properties = new Properties();
        InputStream inputStream = getClass().getResourceAsStream("/application.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        url = properties.getProperty("url");
        try (Connection connection = DriverManager.getConnection(url, properties);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(CREATE_RATINGS_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addRating(Rating rating) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(ADD_RATING_QUERY)) {
            statement.setLong(1, rating.getBookingId());
            statement.setInt(2, rating.getRating());
            statement.executeQuery();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Rating> getRatingsByUserId(Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_RATINGS_BY_USER_ID_QUERY)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Rating> ratings = new ArrayList<>();
                while (resultSet.next()){
                    ratings.add(toRating(resultSet));
                }
                return ratings;
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Rating> getRatingByBookingId(Long bookingId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_RATING_BY_BOOKING_ID_QUERY)) {
            statement.setLong(1, bookingId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Rating rating = toRating(resultSet);
                    return Optional.of(rating);
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<Long, Double> getAllProvidersAverageRating() {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_ALL_PROVIDERS_RATINGS_QUERY)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                Map<Long, Double> ratings = new HashMap<>();
                while (resultSet.next()){
                    ratings.put(resultSet.getLong("provider_id"), resultSet.getDouble("average_rating"));
                }
                return ratings;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Rating toRating(ResultSet resultSet) throws SQLException {
        return new Rating(resultSet.getLong("id"),
                resultSet.getLong("booking_id"),
                resultSet.getInt("rating"));
    }
}
