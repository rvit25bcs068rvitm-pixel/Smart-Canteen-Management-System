package com.canteen.dao;

import com.canteen.database.DBConnection;
import com.canteen.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {

    // Customer registration
    public boolean registerUser(String name, String email, String password) {

        String sql = "INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)";
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        Connection con = DBConnection.getConnection();

        if (con == null) {
            return false;
        }

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            return false;
        }
    }

    // Customer login
    public User loginUser(String email, String password) {

        String sql = "SELECT user_id, name, email, password_hash FROM users WHERE email = ?";

        Connection con = DBConnection.getConnection();

        if (con == null) {
            return null;
        }

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password_hash");
                    boolean passwordMatches;

                    if (storedHash != null && storedHash.startsWith("$2")) {
                        passwordMatches = BCrypt.checkpw(password, storedHash);
                    } else {
                        passwordMatches = password.equals(storedHash);
                    }

                    if (passwordMatches) {
                        return new User(
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("email")
                        );
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
        }

        return null;
    }
}