
package com.canteen.database;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/smart_canteen";

    private static final String USER =
            System.getenv("CANTEEN_DB_USER");

    private static final String PASSWORD =
            System.getenv("CANTEEN_DB_PASSWORD");

    public static Connection getConnection() {

        try {

            if (USER == null || PASSWORD == null) {
                throw new IllegalStateException(
                        "Database environment variables are missing."
                );
            }

            return DriverManager.getConnection(
                    URL, USER, PASSWORD
            );

        } catch (Exception e) {

            System.out.println(
                    "Database connection failed: " + e.getMessage()
            );

            return null;
        }
    }
}

