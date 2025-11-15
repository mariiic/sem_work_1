package org.example.repositories.bookings;

import org.example.helpers.dto.BookingWithClient;
import org.example.helpers.dto.BookingWithProvider;
import org.example.helpers.enums.BookingStatus;
import org.example.models.Booking;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class BookingRepositoryImpl implements BookingRepository {

    private static final String CREATE_BOOKING_TABLE_QUERY = """
            create table if not exists bookings(
                id bigserial primary key,
                client_id bigserial references users(id),
                provider_id bigserial references users(id),
                status varchar(50) not null,
                title text,
                description text,
                created_at timestamp,
                completed_at timestamp
            )
            """;

    private static final String ADD_BOOKING_QUERY = """
            insert into bookings(client_id, provider_id, status, title, description, created_at, completed_at)
            values (?, ?, ?, ?, ?, ?, ?);
            """;

    private static final String GET_BOOKINGS_WITH_CLIENT_BY_ID_QUERY = """
            select b.*, u.login as client_login, u.phone_number as client_phone_number, 
               u.telegram as client_telegram, r.id as review_id, ra.rating as rating
            FROM bookings b 
            LEFT JOIN users u ON b.client_id = u.id
            LEFT JOIN reviews r ON r.target_user_id = b.client_id 
                              AND r.author_id = b.provider_id
                              AND r.author_type = 'PROVIDER'
            LEFT JOIN ratings ra ON ra.booking_id = b.id
                where provider_id = ?;
            """;

    private static final String GET_BOOKINGS_WITH_PROVIDER_BY_ID_QUERY = """
            SELECT b.*, u.login as provider_login, u.phone_number as provider_phone_number, 
                   u.telegram as provider_telegram, r.id as review_id, ra.rating as rating
            FROM bookings b 
            LEFT JOIN users u ON b.provider_id = u.id
            LEFT JOIN reviews r ON r.target_user_id = b.provider_id 
                              AND r.author_id = b.client_id
                              AND r.author_type = 'CLIENT'
            LEFT JOIN ratings ra ON ra.booking_id = b.id
                where client_id = ?;
            """;

    private static final String GET_BOOKING_WITH_PROVIDER_BY_ID_QUERY = """
            SELECT b.*, u.login as provider_login, u.phone_number as provider_phone_number, 
                   u.telegram as provider_telegram, r.id as review_id, ra.rating as rating
            FROM bookings b 
            LEFT JOIN users u ON b.provider_id = u.id
            LEFT JOIN reviews r ON r.target_user_id = b.provider_id 
                              AND r.author_id = b.client_id
                              AND r.author_type = 'CLIENT'
            LEFT JOIN ratings ra ON ra.booking_id = b.id
            WHERE b.id = ?;
    """;

    private static final String DELETE_BOOKING_BY_ID_QUERY = """
            delete from bookings where id = ?;
            """;

    private static final String UPDATE_BOOKING_BY_ID_QUERY = """
            update bookings set
                status = ?,
                completed_at = ?
            where id = ?;
            """;

    private static final String GET_BOOKING_BY_ID_QUERY = """
            select * from bookings where id = ?;
            """;

    private static final String GET_BOOKING_BY_USERS_IDS_QUERY = """
            select * from bookings 
            where client_id = ? and provider_id = ? and status = 'COMPLETED';
            """;

    private final String url;
    private final Properties properties;

    public BookingRepositoryImpl() {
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
            statement.executeUpdate(CREATE_BOOKING_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createBooking(@Nonnull Booking booking) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(ADD_BOOKING_QUERY)) {
            statement.setLong(1, booking.getClientId());
            statement.setLong(2, booking.getProviderId());
            statement.setString(3, booking.getStatus().getStatus());
            statement.setString(4, booking.getTitle());
            statement.setString(5, booking.getDescription());
            statement.setObject(6, booking.getCreatedAt());
            statement.setObject(7, booking.getCompletedAt());
            statement.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Nonnull
    @Override
    public List<BookingWithClient> getBookingsWithClientByProviderId(Long providerId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_BOOKINGS_WITH_CLIENT_BY_ID_QUERY)) {
            statement.setLong(1, providerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<BookingWithClient> bookings = new ArrayList<>();
                while (resultSet.next()){
                    bookings.add(toBookingWithClient(resultSet));
                }
                return bookings;
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<BookingWithProvider> getBookingsWithProviderByUserId(Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_BOOKINGS_WITH_PROVIDER_BY_ID_QUERY)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<BookingWithProvider> bookings = new ArrayList<>();
                while (resultSet.next()){
                    bookings.add(toBookingWithProvider(resultSet));
                }
                return bookings;
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public BookingWithProvider getBookingWithProviderById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_BOOKING_WITH_PROVIDER_BY_ID_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    BookingWithProvider booking = toBookingWithProvider(resultSet);
                    return booking;
                } else {
                    throw new IllegalArgumentException("Нет услуги с таким id");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteBookingById(@Nonnull Long bookingId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(DELETE_BOOKING_BY_ID_QUERY)) {
            statement.setLong(1, bookingId);
            statement.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateBookingById(@Nonnull Long bookingId, BookingStatus status) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(UPDATE_BOOKING_BY_ID_QUERY)) {
            statement.setString(1, status.getStatus());
            if (status == BookingStatus.COMPLETED){
                statement.setObject(2, LocalDateTime.now());
            } else {
                statement.setObject(2, null);
            }
            statement.setLong(3, bookingId);
            statement.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Booking getBookingById(Long bookingId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_BOOKING_BY_ID_QUERY)) {
            statement.setLong(1, bookingId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Booking booking = toBooking(resultSet);
                    return booking;
                } else {
                    throw new IllegalArgumentException("Нет услуги с таким id");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Boolean existsCompletedBookingBetweenUsers(Long clientId, Long providerId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_BOOKING_BY_USERS_IDS_QUERY)) {
            statement.setLong(1, clientId);
            statement.setLong(2, providerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private BookingWithClient toBookingWithClient(ResultSet resultSet) throws SQLException {
        LocalDateTime completedAt = resultSet.getTimestamp("completed_at") != null
                ? resultSet.getTimestamp("completed_at").toLocalDateTime()
                : null;
        return new BookingWithClient(resultSet.getLong("id"),
                resultSet.getLong("client_id"),
                resultSet.getLong("provider_id"),
                resultSet.getString("client_login"),
                resultSet.getString("client_phone_number"),
                resultSet.getString("client_telegram"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                BookingStatus.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                completedAt,
                (Integer) resultSet.getObject("rating"),
                (Long) resultSet.getObject("review_id"));
    }

    private BookingWithProvider toBookingWithProvider(ResultSet resultSet) throws SQLException {
        LocalDateTime completedAt = resultSet.getTimestamp("completed_at") != null
                ? resultSet.getTimestamp("completed_at").toLocalDateTime()
                : null;
        return new BookingWithProvider(resultSet.getLong("id"),
                resultSet.getLong("client_id"),
                resultSet.getLong("provider_id"),
                resultSet.getString("provider_login"),
                resultSet.getString("provider_phone_number"),
                resultSet.getString("provider_telegram"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                BookingStatus.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                completedAt,
                (Integer) resultSet.getObject("rating"),
                (Long) resultSet.getObject("review_id"));
    }

    private Booking toBooking(ResultSet resultSet) throws SQLException {
        LocalDateTime completedAt = resultSet.getTimestamp("completed_at") != null
                ? resultSet.getTimestamp("completed_at").toLocalDateTime()
                : null;
        return new Booking(resultSet.getLong("id"),
                resultSet.getLong("client_id"),
                resultSet.getLong("provider_id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                BookingStatus.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                completedAt);
    }
}
