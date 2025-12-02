package me.zhanshi123.globalprefix;

import me.zhanshi123.globalprefix.cacher.PlayerData;
import me.zhanshi123.jdbcconnectionbridge.ConnectionPoolHandler;
import me.zhanshi123.jdbcconnectionbridge.JdbcConnectionBridge;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static Database instance;

    public static Database getInstance() {
        return instance;
    }

    private ConnectionPoolHandler handler;
    private String table;

    public Database() {
        instance = this;
        initialize();
    }

    public void close() {
    }

    private void initialize() {
        handler = JdbcConnectionBridge.getConnectionPoolHandler();
        table = ConfigManager.getInstance().getTable();
        QUERY = "SELECT * FROM `" + table + "` WHERE `name` = ?;";
        UPDATE = "UPDATE `" + table + "` SET `prefix` = ?,`suffix` = ? WHERE `name` = ?;";
        INSERT = "INSERT INTO `" + table + "` VALUES(?,?,?);";
        DELETE = "DELETE FROM `" + table + "` WHERE `name` = ?;";
        ensureTable();
    }

    private Connection getConnection() throws SQLException {
        return handler.getConnection(ConfigManager.getInstance().getName(), GlobalPrefix.getInstance());
    }

    private void ensureTable() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS `" + table + "` (" +
                    "`name`  varchar(50) NOT NULL ," +
                    "`prefix`  varchar(50) ," +
                    "`suffix`  varchar(50) ," +
                    "PRIMARY KEY (`name`)," +
                    "UNIQUE INDEX `name` (`name`) USING BTREE " +
                    ");");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String QUERY;
    private String UPDATE;
    private String INSERT;
    private String DELETE;

    public PlayerData getData(String name) {
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(QUERY)) {
            preparedStatement.setString(1, name);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    return new PlayerData(name, rs.getString("prefix"), rs.getString("suffix"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateData(PlayerData data) {
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE)) {
            preparedStatement.setString(1, data.getPrefix());
            preparedStatement.setString(2, data.getSuffix());
            preparedStatement.setString(3, data.getName());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertData(PlayerData data) {
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT)) {
            preparedStatement.setString(1, data.getName());
            preparedStatement.setString(2, data.getPrefix());
            preparedStatement.setString(3, data.getSuffix());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteData(String name) {
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE)) {
            preparedStatement.setString(1, name);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
