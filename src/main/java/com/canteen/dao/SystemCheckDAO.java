
package com.canteen.dao;

import com.canteen.database.DBConnection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

public class SystemCheckDAO {

    private final String[] tables = {
        "users",
        "admin_users",
        "food_items",
        "orders",
        "order_details",
        "payments",
        "food_feedback"
    };

    public String[][] checkDatabase() {

        String[][] results = new String[tables.length + 1][2];

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                results[0][0] = "MySQL Connection";
                results[0][1] = "FAILED";
                return results;
            }

            results[0][0] = "MySQL Connection";
            results[0][1] = "CONNECTED";

            DatabaseMetaData metadata = con.getMetaData();

            for (int i = 0; i < tables.length; i++) {

                boolean exists = false;

                try (ResultSet rs = metadata.getTables(
                        con.getCatalog(),
                        null,
                        tables[i],
                        new String[]{"TABLE"})) {

                    exists = rs.next();
                }

                results[i + 1][0] = tables[i];
                results[i + 1][1] =
                    exists ? "AVAILABLE" : "MISSING";
            }

        } catch (Exception e) {

            results[0][0] = "MySQL Connection";
            results[0][1] = "FAILED";
            e.printStackTrace();
        }

        return results;
    }
}
