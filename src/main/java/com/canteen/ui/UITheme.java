
package com.canteen.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

public class UITheme {

    // SOFT PASTEL BLUE COLOUR PALETTE

    public static final Color PRIMARY =
            new Color(165, 195, 225);

    public static final Color BACKGROUND =
            new Color(225, 239, 250);

    public static final Color WHITE =
            new Color(248, 252, 255);

    public static final Color TEXT =
            new Color(55, 75, 95);

    public static final Color SUCCESS =
            new Color(185, 220, 205);

    public static final Color DANGER =
            new Color(225, 175, 175);

    public static final Color LIGHT_PINK =
            new Color(235, 245, 253);

    public static final Color DARK_PINK =
            new Color(85, 135, 180);

    public static final Color BORDER =
            new Color(185, 210, 235);

    // TIMES NEW ROMAN FONTS

    public static final Font NORMAL_FONT =
            new Font("Times New Roman", Font.PLAIN, 16);

    public static final Font BOLD_FONT =
            new Font("Times New Roman", Font.BOLD, 16);

    public static final Font HEADING_FONT =
            new Font("Times New Roman", Font.BOLD, 24);

    // APPLY THEME

    public static void applyTheme() {

        try {
            for (UIManager.LookAndFeelInfo info :
                    UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(
                            info.getClassName()
                    );
                    break;
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Could not apply Nimbus theme."
            );
        }

        UIManager.put("defaultFont", NORMAL_FONT);
        UIManager.put("Label.font", NORMAL_FONT);
        UIManager.put("Button.font", BOLD_FONT);
        UIManager.put("TextField.font", NORMAL_FONT);
        UIManager.put("PasswordField.font", NORMAL_FONT);
        UIManager.put("TextArea.font", NORMAL_FONT);
        UIManager.put("ComboBox.font", NORMAL_FONT);
        UIManager.put("Table.font", NORMAL_FONT);
        UIManager.put("TableHeader.font", BOLD_FONT);
        UIManager.put("Menu.font", NORMAL_FONT);
        UIManager.put("MenuItem.font", NORMAL_FONT);

        UIManager.put("Panel.background",
                new ColorUIResource(BACKGROUND));

        UIManager.put("OptionPane.background",
                new ColorUIResource(WHITE));

        UIManager.put("Viewport.background",
                new ColorUIResource(BACKGROUND));

        UIManager.put("ScrollPane.background",
                new ColorUIResource(BACKGROUND));

        UIManager.put("TabbedPane.background",
                new ColorUIResource(BACKGROUND));

        UIManager.put("TextField.background",
                new ColorUIResource(WHITE));

        UIManager.put("PasswordField.background",
                new ColorUIResource(WHITE));

        UIManager.put("TextArea.background",
                new ColorUIResource(WHITE));

        UIManager.put("ComboBox.background",
                new ColorUIResource(WHITE));

        UIManager.put("Label.foreground",
                new ColorUIResource(TEXT));

        UIManager.put("Button.foreground",
                new ColorUIResource(TEXT));

        UIManager.put("TextField.foreground",
                new ColorUIResource(TEXT));

        UIManager.put("Table.foreground",
                new ColorUIResource(TEXT));

        UIManager.put("Button.background",
                new ColorUIResource(PRIMARY));

        UIManager.put("Button.focus",
                new ColorUIResource(LIGHT_PINK));

        UIManager.put("Table.background",
                new ColorUIResource(WHITE));

        UIManager.put("Table.selectionBackground",
                new ColorUIResource(PRIMARY));

        UIManager.put("Table.selectionForeground",
                new ColorUIResource(TEXT));

        UIManager.put("TableHeader.background",
                new ColorUIResource(LIGHT_PINK));

        UIManager.put("TableHeader.foreground",
                new ColorUIResource(TEXT));

        UIManager.put("Component.borderColor",
                new ColorUIResource(BORDER));

        UIManager.put("control",
                new ColorUIResource(BACKGROUND));

        UIManager.put("nimbusBase",
                new ColorUIResource(PRIMARY));

        UIManager.put("nimbusBlueGrey",
                new ColorUIResource(LIGHT_PINK));

        UIManager.put("nimbusLightBackground",
                new ColorUIResource(WHITE));

        UIManager.put("text",
                new ColorUIResource(TEXT));
    }

    // STYLE BUTTONS

    public static void styleButton(JButton button) {

        button.setFont(BOLD_FONT);
        button.setBackground(PRIMARY);
        button.setForeground(TEXT);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(10, 18, 10, 18)
                )
        );
    }

    // STYLE PANELS

    public static void stylePanel(JPanel panel) {

        panel.setBackground(BACKGROUND);
    }

    // STYLE HEADINGS

    public static void styleHeading(JLabel label) {

        label.setFont(HEADING_FONT);
        label.setForeground(DARK_PINK);
    }

    // STYLE FOOD CARDS

    public static void styleFoodCard(JPanel card) {

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 2, true),
                        new EmptyBorder(15, 15, 15, 15)
                )
        );
    }

    // STYLE FOOD NAMES

    public static void styleFoodName(JLabel label) {

        label.setFont(
                new Font("Times New Roman", Font.BOLD, 20)
        );

        label.setForeground(DARK_PINK);
    }

    // STYLE FOOD PRICES

    public static void styleFoodPrice(JLabel label) {

        label.setFont(
                new Font("Times New Roman", Font.BOLD, 18)
        );

        label.setForeground(TEXT);
    }

    // STYLE SECTION HEADINGS

    public static void styleSectionHeading(JLabel label) {

        label.setFont(
                new Font("Times New Roman", Font.BOLD, 24)
        );

        label.setForeground(DARK_PINK);
    }
}
