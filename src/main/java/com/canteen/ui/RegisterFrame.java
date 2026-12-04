package com.canteen.ui;

import com.canteen.dao.UserDAO;
import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;

    public RegisterFrame() {

        setTitle("Smart Canteen - Registration");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();

        JButton registerButton = new JButton("Register");

        panel.add(new JLabel("Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel(""));
        panel.add(registerButton);

        registerButton.addActionListener(e -> register());

        add(panel);
        setVisible(true);
    }

    private void register() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.");
            return;
        }

        if (password.length() < 8) {
            JOptionPane.showMessageDialog(
                this, "Password must contain at least 8 characters."
            );
            return;
        }

        boolean success = new UserDAO().registerUser(name, email, password);

        if (success) {
            JOptionPane.showMessageDialog(
                this, "Registration successful! Please log in."
            );
            dispose();
            new LoginFrame();
        } else {
            JOptionPane.showMessageDialog(
                this, "Registration failed. This email may already be registered."
            );
        }
    }
}
