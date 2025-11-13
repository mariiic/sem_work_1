package org.example.repositories.session;

import org.example.models.Session;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Properties;

public class SessionRepositoryImpl implements SessionRepository {
    private static final String CREATE_SESSIONS_TABLE_QUERY = """
            create table if not exists sessions(
                id varchar(50) primary key,
                user_id bigint not null,
                expire_at timestamp default current_timestamp
            );
            """;

    private static final String ADD_SESSION_QUERY = """
            insert into sessions(id, user_id, expire_at) values (?, ?, ?);
            """;

    private static final String GET_SESSION_BY_ID = """
            select * from sessions where id = ?;
            """;

    private final String url;
    private final Properties properties;

    public SessionRepositoryImpl() {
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
            statement.executeUpdate(CREATE_SESSIONS_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addSession(String sessionId, Long userId, LocalDateTime expireAt) {
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement statement = connection.prepareStatement(ADD_SESSION_QUERY)) {
            statement.setString(1, sessionId);
            statement.setLong(2, userId);
            statement.setTimestamp(3, Timestamp.valueOf(expireAt));
            statement.execute();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Session getSessionById(String sessionId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_SESSION_BY_ID)) {
            statement.setString(1, sessionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Session session = toSession(resultSet);
                    return session;
                } else {
                    throw new IllegalArgumentException("Сессия не найдена");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Session toSession(ResultSet resultSet) throws SQLException {
        return new Session(resultSet.getString("id"),
                resultSet.getLong("user_id"),
                resultSet.getTimestamp("expire_at").toLocalDateTime());
    }
}
