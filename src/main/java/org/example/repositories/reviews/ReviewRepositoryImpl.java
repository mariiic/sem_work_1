package org.example.repositories.reviews;

import org.example.helpers.dto.ReviewDTO;
import org.example.helpers.enums.ReviewAuthorType;
import org.example.models.Review;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ReviewRepositoryImpl implements ReviewRepository {
    private static final String CREATE_REVIEWS_TABLE_QUERY = """
            create table if not exists reviews(
                id bigserial primary key,
                author_id bigserial references users(id),
                target_user_id bigserial references users(id),
                author_type varchar(50) not null,
                review_text text not null,
                created_at timestamp
            );
            """;

    private static final String ADD_REVIEW_QUERY = """
            insert into reviews(author_id, target_user_id, author_type, review_text, created_at)
            values (?, ?, ?, ?, ?);
            """;

    private static final String GET_REVIEW_BY_ID_QUERY = """
            select * from reviews where id = ?;
            """;

    private static final String GET_REVIEW_BY_USERS_IDS_QUERY = """
            select * from reviews where author_id = ? and target_user_id = ? and author_type = ?;
            """;

    private static final String GET_REVIEWS_WITH_AUTHOR_LOGIN_BY_AUTHOR_TYPE_QUERY = """
            select r.*, u.login as author_login 
            from reviews r
            left join users u on r.author_id = u.id
            where r.target_user_id = ? and r.author_type = ?;
            """;

    private static final String DELETE_REVIEW_BY_ID_QUERY = """
            delete from reviews where id = ?;
            """;

    private final String url;
    private final Properties properties;

    public ReviewRepositoryImpl() {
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
            statement.executeUpdate(CREATE_REVIEWS_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addReview(Review review) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(ADD_REVIEW_QUERY)) {
            statement.setLong(1, review.getAuthorId());
            statement.setLong(2, review.getTargetUserId());
            statement.setString(3, review.getAuthorType().getType());
            statement.setString(4, review.getReviewText());
            statement.setObject(5, review.getCreatedAt());
            statement.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ReviewDTO> getReviewsWithAuthorLoginByAuthorType(Long userId, ReviewAuthorType reviewAuthorType) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_REVIEWS_WITH_AUTHOR_LOGIN_BY_AUTHOR_TYPE_QUERY)) {
            statement.setLong(1, userId);
            statement.setString(2, reviewAuthorType.getType());
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ReviewDTO> reviews = new ArrayList<>();
                while (resultSet.next()){
                    reviews.add(toReviewWithAuthorLogin(resultSet));
                }
                return reviews;
            }
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Review getReviewById(Long reviewId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_REVIEW_BY_ID_QUERY)) {
            statement.setLong(1, reviewId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Review review = toReview(resultSet);
                    return review;
                } else {
                    throw new IllegalArgumentException("Нет отзыва с таким id");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteReviewById(Long reviewId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(DELETE_REVIEW_BY_ID_QUERY)) {
            statement.setLong(1, reviewId);
            statement.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Boolean existsReviewBetweenUsers(Long authorId, Long targetUserId, String authorType) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement statement = connection.prepareStatement(GET_REVIEW_BY_USERS_IDS_QUERY)) {
            statement.setLong(1, authorId);
            statement.setLong(2, targetUserId);
            statement.setString(3, authorType);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private ReviewDTO toReviewWithAuthorLogin(ResultSet resultSet) throws SQLException {
        return new ReviewDTO(resultSet.getLong("id"),
                resultSet.getLong("author_id"),
                resultSet.getString("author_login"),
                resultSet.getLong("target_user_id"),
                ReviewAuthorType.valueOf(resultSet.getString("author_type")),
                resultSet.getString("review_text"),
                resultSet.getTimestamp("created_at").toLocalDateTime());
    }

    private Review toReview(ResultSet resultSet) throws SQLException {
        return new Review(resultSet.getLong("id"),
                resultSet.getLong("author_id"),
                resultSet.getLong("target_user_id"),
                ReviewAuthorType.valueOf(resultSet.getString("author_type")),
                resultSet.getString("review_text"),
                resultSet.getTimestamp("created_at").toLocalDateTime());
    }
}
