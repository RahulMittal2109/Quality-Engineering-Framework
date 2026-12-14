package com.framework.database;

import com.framework.core.ConfigReader;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                ConfigReader.getRequired("db.url"),
                ConfigReader.getRequired("db.user"),
                ConfigReader.getRequired("db.password"));
    }
}
