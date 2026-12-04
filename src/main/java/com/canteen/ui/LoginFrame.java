package com.canteen.ui;

import com.canteen.dao.UserDAO;
import com.canteen.model.User;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginFrame() {

        setTitle("Smart Canteen - Login");
        setSize(400, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        emailField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton registerButton=new JButton("Register");

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel(""));
        panel.add(loginButton);
        panel.add(new JLabel(""));
        panel.add(registerButton);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> new RegisterFrame());

        add(panel);
        setVisible(true);
    }

    private void login() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = new UserDAO().loginUser(email, password);

        if (user != null) {
            JOptionPane.showMessageDialog(this,
                    "Welcome " + user.getName() + "!");
            dispose();
            new MenuFrame(user);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid email or password.");
        }
    }
}