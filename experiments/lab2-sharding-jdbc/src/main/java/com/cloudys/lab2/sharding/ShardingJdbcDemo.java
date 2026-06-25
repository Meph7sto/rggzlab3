package com.cloudys.lab2.sharding;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import javax.sql.DataSource;
import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;

public final class ShardingJdbcDemo {

    private ShardingJdbcDemo() {
    }

    public static void main(String[] args) throws Exception {
        Path configPath = resolveConfigPath(args);
        System.out.println("Using ShardingSphere config: " + configPath.toAbsolutePath());

        DataSource dataSource = YamlShardingSphereDataSourceFactory.createDataSource(configPath.toFile());
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            resetData(statement);
            insertData(statement);
            printLogicalQuery(statement);
            printExpectedRouting();
        }
    }

    private static Path resolveConfigPath(String[] args) {
        if (args.length > 0) {
            return Path.of(args[0]);
        }

        return List.of(
                        Path.of("src/main/resources/sharding-config.yaml"),
                        Path.of("experiments/lab2-sharding-jdbc/src/main/resources/sharding-config.yaml")
                )
                .stream()
                .filter(Files::exists)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Cannot find sharding-config.yaml"));
    }

    private static void resetData(Statement statement) throws SQLException {
        statement.executeUpdate("DELETE FROM users");
        statement.executeUpdate("DELETE FROM item");
    }

    private static void insertData(Statement statement) throws SQLException {
        statement.executeUpdate("INSERT INTO users(id, name) VALUES (1, 'admin')");
        statement.executeUpdate("INSERT INTO users(id, name) VALUES (2, 'tester')");

        for (int id = 1; id <= 6; id++) {
            statement.executeUpdate("INSERT INTO item(id, value) VALUES (" + id + ", " + (id * 100) + ")");
        }
    }

    private static void printLogicalQuery(Statement statement) throws SQLException {
        System.out.println("=== users logical table ===");
        try (ResultSet resultSet = statement.executeQuery("SELECT id, name FROM users ORDER BY id")) {
            while (resultSet.next()) {
                System.out.printf("users id=%d name=%s%n", resultSet.getInt("id"), resultSet.getString("name"));
            }
        }

        System.out.println("=== item logical table ===");
        try (ResultSet resultSet = statement.executeQuery("SELECT id, value FROM item ORDER BY id")) {
            while (resultSet.next()) {
                System.out.printf("item id=%d value=%d%n", resultSet.getInt("id"), resultSet.getInt("value"));
            }
        }
    }

    private static void printExpectedRouting() {
        System.out.println("=== expected physical routing ===");
        for (int id = 1; id <= 6; id++) {
            String database = "db" + (id % 2 + 2);
            System.out.printf("item id=%d -> %s.item%n", id, database);
        }
    }
}
