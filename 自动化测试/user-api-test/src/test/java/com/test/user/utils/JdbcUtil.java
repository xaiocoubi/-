package com.test.user.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class JdbcUtil {

    private static final String DB_URL;
    private static final String DB_USERNAME;
    private static final String DB_PASSWORD;

    static {
        Properties properties = new Properties();

        try (InputStream inputStream = JdbcUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (inputStream == null) {
                throw new RuntimeException("未找到 config.properties 配置文件");
            }

            properties.load(inputStream);

            DB_URL = properties.getProperty("db.url");
            DB_USERNAME = properties.getProperty("db.username");
            DB_PASSWORD = properties.getProperty("db.password");

        } catch (IOException e) {
            throw new RuntimeException("读取 config.properties 失败", e);
        }
    }

    private JdbcUtil() {
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }

    public static int countUserByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM user_account WHERE username = ?";

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
                return 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("查询用户数量失败，username = " + username, e);
        }
    }

    public static String findPasswordByUsername(String username) {
        String sql = "SELECT password FROM user_account WHERE username = ?";

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("password");
                }
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("查询用户密码失败，username = " + username, e);
        }
    }

    public static Integer findStatusByUsername(String username) {
        String sql = "SELECT status FROM user_account WHERE username = ?";

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("status");
                }
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("查询用户状态失败，username = " + username, e);
        }
    }

    public static void deleteUserByUsername(String username) {
        String sql = "DELETE FROM user_account WHERE username = ?";

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("删除测试用户失败，username = " + username, e);
        }
    }

    public static void deleteTestUsersByPrefix(String prefix) {
        String sql = "DELETE FROM user_account WHERE username LIKE ?";

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, prefix + "%");
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("按前缀清理测试用户失败，prefix = " + prefix, e);
        }
    }
}