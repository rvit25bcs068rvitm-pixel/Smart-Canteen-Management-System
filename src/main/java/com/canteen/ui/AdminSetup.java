package com.canteen.ui;

import com.canteen.dao.AdminDAO;

import javax.swing.*;

public class AdminSetup {

    public static void main(String[] args) {

        UITheme.applyTheme();

        SwingUtilities.invokeLater(() -> {

            AdminDAO dao = new AdminDAO();

            if (dao.adminExists()) {

                JOptionPane.showMessageDialog(
                        null,
                        "An admin account already exists."
                );

                return;
            }

            JTextField usernameField = new JTextField();

            JPasswordField passwordField =
                    new JPasswordField();

            JPasswordField confirmPasswordField =
                    new JPasswordField();

            Object[] fields = {
                    "Create Admin Username:",
                    usernameField,
                    "Create Admin Password:",
                    passwordField,
                    "Confirm Admin Password:",
                    confirmPasswordField
            };

            int result = JOptionPane.showConfirmDialog(
                    null,
                    fields,
                    "Create First Admin Account",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String username =
                    usernameField.getText().trim();

            String password =
                    new String(passwordField.getPassword());

            String confirmPassword =
                    new String(confirmPasswordField.getPassword());

            if (username.isEmpty()
                    || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                JOptionPane.showMessageDialog(
                        null,
                        "Please fill in all fields."
                );

                return;
            }

            if (password.length() < 8) {

                JOptionPane.showMessageDialog(
                        null,
                        "Password must contain at least 8 characters."
                );

                return;
            }

            if (!password.equals(confirmPassword)) {

                JOptionPane.showMessageDialog(
                        null,
                        "Passwords do not match."
                );

                return;
            }

            boolean created =
                    dao.createAdmin(username, password);

            if (created) {

                JOptionPane.showMessageDialog(
                        null,
                        "Admin account created successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        null,
                        "Could not create admin account. "
                                + "Check your database connection."
                );
            }
        });
    }
}