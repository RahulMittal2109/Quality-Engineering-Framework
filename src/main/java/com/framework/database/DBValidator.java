package com.framework.database;

import java.sql.SQLException;

public final class DBValidator {
    private DBValidator() {
    }

    public static boolean recordExists(String query, Object... parameters) throws SQLException {
        return DBManager.executeQuery(query, resultSet -> resultSet.next(), parameters);
    }
}
