package com.canteen.dao;

import com.canteen.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.mindrot.jbcrypt.BCrypt;

public class AdminDAO {

    public boolean loginAdmin(String username, String password) {

        String sql = "SELECT password_hash FROM admin_users "
                   + "WHERE username = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String storedHash =
                                rs.getString("password_hash");

                        return BCrypt.checkpw(password, storedHash);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Admin login error: " + e.getMessage()
            );
        }

        return false;
    }

    public boolean createAdmin(String username, String password) {

        String sql = "INSERT INTO admin_users "
                   + "(username, password_hash) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            String hashedPassword = BCrypt.hashpw(
                    password,
                    BCrypt.gensalt(12)
            );

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, hashedPassword);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println(
                    "Admin creation error: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean adminExists() {

        String sql = "SELECT COUNT(*) FROM admin_users";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            System.out.println(
                    "Admin check error: " + e.getMessage()
            );
        }

        return false;
    }
}