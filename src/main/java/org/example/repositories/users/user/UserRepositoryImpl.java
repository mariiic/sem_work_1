package org.example.repositories.users.user;

import org.example.models.users.Provider;
import org.example.models.users.User;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class UserRepositoryImpl implements UserRepository {

    private final static String CREATE_USERS_TABLE_QUERY = """
            create table if not exists users(
                id bigserial primary key,
                login varchar(50) unique,
                password_hash varchar(512),
                salt varchar(50) not null,
                telegram text,
                phone_number varchar(11),
                is_provider bool
            )
            """;

    private final static String SAVE_USER_QUERY = """
            insert into users(login, password_hash, salt, telegram, phone_number, is_provider)
            values (?, ?, ?, ?, ?, ?) returning id;
            """;

    private final static String GET_USER_BY_LOGIN_QUERY = """
            select u.*, p.* 
            from users u 
            left join providers p on p.user_id = u.id
            where login = ?;
            """;

    private final static String IS_LOGIN_EXIST_QUERY = """
            select u.id
            from users u 
            where login = ?;
            """;

    private final static String GET_USER_BY_ID_QUERY = """
            select u.*, p.* 
            from users u 
            left join providers p on p.user_id = u.id
            where id = ?;
            """;

    private final static String UPDATE_USER_BY_ID = """
            update users set 
                login = ?,
                password_hash = ?,
                salt = ?,
                telegram = ?,
                phone_number = ?,
            where id = ?;
            """;

    private final static String UPDATE_IS_PROVIDER_BY_ID = """
            update users set 
                is_provider = ?
            where id = ?;
            """;

    private final static String DELETE_USER_BY_ID = """
            delete from users where id = ?;
            """;

    private final String url;
    private final Properties properties;

    public UserRepositoryImpl() {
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
            statement.executeUpdate(CREATE_USERS_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long createUser(User user) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(SAVE_USER_QUERY)) {
            statement.setString(1, user.getLogin());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getSalt());
            statement.setString(4, user.getTelegram());
            statement.setString(5, user.getPhoneNumber());
            statement.setBoolean(6, user.isServiceProvider());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                Long userId = resultSet.getLong(1);
                resultSet.close();
                return userId;
            }
            throw new IllegalArgumentException("User id not created");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public User getUserByLogin(String login) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_USER_BY_LOGIN_QUERY)) {
            statement.setString(1, login);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    User user = toUser(resultSet);
                    return user;
                } else {
                    throw new IllegalArgumentException("Нет пользователя с таким логином");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public User getUserById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_USER_BY_ID_QUERY)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    User user = toUser(resultSet);
                    return user;
                } else {
                    throw new IllegalArgumentException("Нет пользователя с таким id");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateUserById(User user) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(UPDATE_USER_BY_ID)) {
            statement.setString(1, user.getLogin());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getSalt());
            statement.setString(4, user.getTelegram());
            statement.setString(5, user.getPhoneNumber());
            statement.setLong(6, user.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateIsProviderById(Long userId, Boolean isProvider) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(UPDATE_IS_PROVIDER_BY_ID)) {
            statement.setBoolean(1, isProvider);
            statement.setLong(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteUserById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(DELETE_USER_BY_ID)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Boolean isLoginExist(String login) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(IS_LOGIN_EXIST_QUERY)) {
            statement.setString(1, login);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private User toUser(ResultSet resultSet) throws SQLException {
        return new User(resultSet.getLong("id"),
                resultSet.getString("login"),
                resultSet.getString("password_hash"),
                resultSet.getString("salt"),
                resultSet.getString("telegram"),
                resultSet.getString("phone_number"),
                resultSet.getBoolean("is_provider"),
                getProviderFromUser(resultSet));
    }

    private Provider getProviderFromUser(ResultSet resultSet) throws SQLException {
        if (!resultSet.getBoolean("is_provider")){
            return null;
        }
        return new Provider(resultSet.getLong("user_id"),
                resultSet.getLong("service_type_id"),
                resultSet.getString("description"),
                resultSet.getInt("price_min"),
                resultSet.getInt("price_max"));
    }
}