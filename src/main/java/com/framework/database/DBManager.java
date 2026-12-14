package com.framework.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBManager {
    @FunctionalInterface
    public interface ResultSetHandler<T> {
        T handle(ResultSet resultSet) throws SQLException;
    }

    public static <T> T executeQuery(
            String query,
            ResultSetHandler<T> handler, Object... parameters) throws SQLException {
        try (Connection connection = DBConnection.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            for (int index = 0; index < parameters.length; index++) {
                statement.setObject(index + 1, parameters[index]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return handler.handle(resultSet);
            }
        }
    }
}
