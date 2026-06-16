package com.example.userapi.dao;

import com.example.userapi.dto.RegisterRequest;
import com.example.userapi.model.UserAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int countByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM user_account WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count == null ? 0 : count;
    }

    public void insertUser(RegisterRequest request) {
        String sql = """
                INSERT INTO user_account(username, password, phone, email, status)
                VALUES (?, ?, ?, ?, 1)
                """;
        jdbcTemplate.update(
                sql,
                request.username(),
                request.password(),
                request.phone(),
                request.email()
        );
    }

    public Optional<UserAccount> findByUsername(String username) {
        String sql = """
                SELECT id, username, password, phone, email, status, create_time, update_time
                FROM user_account
                WHERE username = ?
                """;

        List<UserAccount> users = jdbcTemplate.query(sql, this::mapRow, username);
        return users.stream().findFirst();
    }

    public Optional<UserAccount> findById(Long id) {
        String sql = """
                SELECT id, username, password, phone, email, status, create_time, update_time
                FROM user_account
                WHERE id = ?
                """;

        List<UserAccount> users = jdbcTemplate.query(sql, this::mapRow, id);
        return users.stream().findFirst();
    }

    public void updatePassword(Long id, String newPassword) {
        String sql = "UPDATE user_account SET password = ? WHERE id = ?";
        jdbcTemplate.update(sql, newPassword, id);
    }

    public void deleteByUsernamePrefix(String prefix) {
        String sql = "DELETE FROM user_account WHERE username LIKE ?";
        jdbcTemplate.update(sql, prefix + "%");
    }

    private UserAccount mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new UserAccount(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getInt("status"),
                rs.getTimestamp("create_time").toLocalDateTime(),
                rs.getTimestamp("update_time").toLocalDateTime()
        );
    }
}