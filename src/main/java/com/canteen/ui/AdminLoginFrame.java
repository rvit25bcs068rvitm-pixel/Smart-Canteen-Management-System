package com.canteen.ui;

import com.canteen.dao.AdminDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminLoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private AdminDAO adminDAO;

    public AdminLoginFrame() {

        adminDAO = new AdminDAO();

        setTitle("Smart Canteen - Admin Login");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        UITheme.applyTheme();

        JLabel heading = new JLabel(
                "ADMIN LOGIN",
                SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        JLabel usernameLabel = new JLabel("Username:");
        JLabel passwordLabel = new JLabel("Password:");

        usernameLabel.setFont(UITheme.BOLD_FONT);
        passwordLabel.setFont(UITheme.BOLD_FONT);

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        usernameField.setFont(UITheme.NORMAL_FONT);
        passwordField.setFont(UITheme.NORMAL_FONT);

        JButton loginButton = new JButton("Login");
        JButton backButton = new JButton("Back");

        UITheme.styleButton(loginButton);
        UITheme.styleButton(backButton);

        JPanel formPanel = new JPanel(
                new GridLayout(2, 2, 12, 18)
        );

        formPanel.setBackground(UITheme.BACKGROUND);

        formPanel.add(usernameLabel);
        formPanel.add(usernameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(loginButton);
        buttonPanel.add(backButton);

        JPanel mainPanel = new JPanel(
                new BorderLayout(20, 25)
        );

        mainPanel.setBackground(UITheme.BACKGROUND);

        mainPanel.setBorder(
                new EmptyBorder(30, 35, 30, 35)
        );

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loginButton.addActionListener(e -> login());

        passwordField.addActionListener(e -> login());

        backButton.addActionListener(e -> {
            dispose();
            MainFrame.showMainScreen();
        });

        setVisible(true);
    }

    private void login() {

        String username = usernameField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password."
            );

            return;
        }

        boolean success =
                adminDAO.loginAdmin(username, password);

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    "Admin login successful!"
            );

            dispose();

            new AdminFrame();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid admin username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            passwordField.setText("");
        }
    }
}