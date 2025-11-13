package org.example.repositories;

import org.example.helpers.dto.ProviderDTO;
import org.example.models.ServiceType;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ServiceTypeRepositoryImpl implements ServiceTypeRepository {
    private final static String CREATE_SERVICE_TYPES_TABLE_QUERY = """
            create table if not exists service_types(
                id bigserial primary key,
                type varchar(100) not null unique
            );
            """;

    private final static String GET_ALL_SERVICE_TYPES = """
            select * from service_types;
            """;

    private final String url;
    private final Properties properties;

    public ServiceTypeRepositoryImpl() {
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
            statement.executeUpdate(CREATE_SERVICE_TYPES_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ServiceType> getAllServiceTypes() {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_ALL_SERVICE_TYPES)){
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ServiceType> serviceTypes = new ArrayList<>();
                while (resultSet.next()){
                    serviceTypes.add(toServiceType(resultSet));
                }
                return serviceTypes;
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    private ServiceType toServiceType(ResultSet resultSet) throws SQLException {
        return new ServiceType(resultSet.getLong("id"),
                resultSet.getString("type"));
    }
}
