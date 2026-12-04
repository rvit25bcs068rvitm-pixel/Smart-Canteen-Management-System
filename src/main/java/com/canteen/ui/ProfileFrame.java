
package com.canteen.ui;

import com.canteen.model.User;
import javax.swing.*;
import java.awt.*;

public class ProfileFrame extends JFrame {

    public ProfileFrame(User user) {

        setTitle("Customer Profile");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = new JLabel("CUSTOMER PROFILE", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel id = new JLabel("Customer ID: " + user.getUserId());
        JLabel name = new JLabel("Name: " + user.getName());
        JLabel email = new JLabel("Email: " + user.getEmail());

        panel.add(heading);
        panel.add(id);
        panel.add(name);
        panel.add(email);

        add(panel);
        setVisible(true);
    }
}
