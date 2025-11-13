package org.example.repositories.users.provider;

import org.example.models.users.Provider;
import org.example.helpers.dto.ProviderDTO;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ProviderRepositoryImpl implements ProviderRepository{
    private final static String CREATE_PROVIDERS_TABLE_QUERY = """
            create table if not exists providers(
                user_id bigserial references users(id),
                service_type_id bigserial references service_types(id),
                description text,
                price_min integer,
                price_max integer
            );
            """;

    private final static String SAVE_PROVIDER_QUERY = """
            insert into providers(user_id, service_type_id, description, price_min, price_max)
            values (?, ?, ?, ?, ?) returning user_id;
            """;

    private final static String GET_PROVIDER_BY_ID_QUERY = """
            select * from providers where user_id = ?;
            """;

    private final static String GET_PROVIDER_DTO_BY_ID_QUERY = """
            select p.*,
                    u.login as login,
                    u.telegram as telegram,
                    u.phone_number as phone_number
            from providers p 
            left join users u on u.id = p.user_id
            where user_id = ?;
            """;

    private final static String GET_ALL_PROVIDERS_IN_ORDER = """
            SELECT p.*,
                    u.login as login,
                    u.telegram as telegram,
                    u.phone_number as phone_number
            FROM providers p
            left join users u on u.id = p.user_id
            ORDER BY
                 CASE WHEN ? = 'ASC' THEN price_min END ASC,
                 CASE WHEN ? = 'DESC' THEN price_min END DESC
            OFFSET ?
            LIMIT ?;
            """;

    private final static String GET_ALL_PROVIDERS_BY_SERVICE_TYPE_IN_ORDER = """
            SELECT p.*,
                    u.login as login,
                    u.telegram as telegram,
                    u.phone_number as phone_number
            FROM providers p
            left join users u on u.id = p.user_id
            where service_type_id = ?
            ORDER BY
                 CASE WHEN ? = 'ASC' THEN price_min END ASC,
                 CASE WHEN ? = 'DESC' THEN price_min END DESC
            OFFSET ?
            LIMIT ?;
            """;

    private final static String UPDATE_PROVIDER_BY_ID = """
            update providers set 
                service_type_id = ?,
                description = ?,
                price_min = ?,
                price_max = ?,
            where user_id = ?;
            """;

    private final static String DELETE_PROVIDER_BY_ID = """
            delete from providers where user_id = ?;
            """;

    private final String url;
    private final Properties properties;

    public ProviderRepositoryImpl() {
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
            statement.executeUpdate(CREATE_PROVIDERS_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void saveProviderOnExistingUser(Provider provider) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(SAVE_PROVIDER_QUERY)){
            statement.setLong(1, provider.getUserId());
            statement.setLong(2, provider.getServiceTypeId());
            statement.setString(3, provider.getDescription());
            statement.setInt(4, provider.getMinPrice());
            statement.setInt(5, provider.getMaxPrice());
            ResultSet resultSet = statement.executeQuery();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Provider getProviderById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(GET_PROVIDER_BY_ID_QUERY)){
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()){
                    Provider provider = toProvider(resultSet);
                    return provider;
                } else {
                    throw new IllegalArgumentException("Нет provider с таким id");
                }
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public ProviderDTO getProviderDTOById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(GET_PROVIDER_DTO_BY_ID_QUERY)){
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()){
                    ProviderDTO provider = toProviderDTO(resultSet);
                    return provider;
                } else {
                    throw new IllegalArgumentException("Нет provider с таким id");
                }
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ProviderDTO> getAllProvidersInOrder(String order, int offset, int limit) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_ALL_PROVIDERS_IN_ORDER)){
            statement.setString(1, order);
            statement.setString(2, order);
            statement.setInt(3, offset);
            statement.setInt(4, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ProviderDTO> providers = new ArrayList<>();
                while (resultSet.next()){
                    providers.add(toProviderDTO(resultSet));
                }
                return providers;
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ProviderDTO> getAllProvidersByServiceTypeInOrder(Long serviceTypeId, String order, int offset, int limit) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_ALL_PROVIDERS_BY_SERVICE_TYPE_IN_ORDER)){
            statement.setLong(1, serviceTypeId);
            statement.setString(2, order);
            statement.setString(3, order);
            statement.setInt(4, offset);
            statement.setInt(5, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ProviderDTO> providers = new ArrayList<>();
                while (resultSet.next()){
                    providers.add(toProviderDTO(resultSet));
                }
                return providers;
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateProviderById(Provider provider) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(UPDATE_PROVIDER_BY_ID)){
            statement.setLong(1, provider.getServiceTypeId());
            statement.setString(2, provider.getDescription());
            statement.setInt(3, provider.getMinPrice());
            statement.setInt(4, provider.getMaxPrice());
            statement.setLong(5, provider.getUserId());
            statement.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteProviderById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(DELETE_PROVIDER_BY_ID)){
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    private ProviderDTO toProviderDTO(ResultSet resultSet) throws SQLException {
        return new ProviderDTO(resultSet.getLong("user_id"),
                resultSet.getLong("service_type_id"),
                resultSet.getString("description"),
                resultSet.getInt("price_min"),
                resultSet.getInt("price_max"),
                resultSet.getString("login"),
                resultSet.getString("telegram"),
                resultSet.getString("phone_number"),
                null);
    }

    private Provider toProvider(ResultSet resultSet) throws SQLException {
        return new Provider(resultSet.getLong("user_id"),
                resultSet.getLong("service_type_id"),
                resultSet.getString("description"),
                resultSet.getInt("price_min"),
                resultSet.getInt("price_max"));
    }
}