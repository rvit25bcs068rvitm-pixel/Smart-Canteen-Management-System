
package com.canteen.ui;

import com.canteen.model.User;
import com.canteen.model.CartItem;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.io.File;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class BillFrame extends JFrame {

    public BillFrame(User user, int orderId,
                     ArrayList<CartItem> cart,
                     double totalAmount) {

        this(user, orderId, cart, totalAmount,
             "Not provided", "Not provided", "Not provided");
    }

    public BillFrame(User user, int orderId,
                     ArrayList<CartItem> cart,
                     double totalAmount,
                     String paymentMethod,
                     String paymentStatus,
                     String transactionReference) {

        setTitle("Smart Canteen - Order Receipt");
        setSize(550, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea billArea = new JTextArea();
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        StringBuilder bill = new StringBuilder();

        bill.append("========================================\n");
        bill.append("             SMART CANTEEN\n");
        bill.append("                RECEIPT\n");
        bill.append("========================================\n\n");

        bill.append("Order ID   : ").append(orderId).append("\n");
        bill.append("Customer   : ").append(user.getName()).append("\n");
        bill.append("Email      : ").append(user.getEmail()).append("\n");

        bill.append("Date       : ").append(
            new SimpleDateFormat("dd-MM-yyyy HH:mm:ss")
                .format(new Date())
        ).append("\n");

        bill.append("----------------------------------------\n");
        bill.append(String.format("%-20s %4s %10s\n",
                                  "Food", "Qty", "Amount"));
        bill.append("----------------------------------------\n");

        for (CartItem item : cart) {

            String foodName = item.getFood().getFoodName();
            int quantity = item.getQuantity();
            double subtotal = item.getSubtotal();

            bill.append(String.format(
                "%-20.20s %4d %10.2f\n",
                foodName, quantity, subtotal
            ));
        }

        bill.append("----------------------------------------\n");

        bill.append(String.format(
            "TOTAL AMOUNT: Rs. %.2f\n", totalAmount
        ));

        bill.append("----------------------------------------\n");
        bill.append("             PAYMENT DETAILS\n");
        bill.append("----------------------------------------\n");

        bill.append("Payment Method : ")
            .append(paymentMethod).append("\n");

        bill.append("Payment Status : ")
            .append(paymentStatus).append("\n");

        bill.append("Transaction Ref: ")
            .append(transactionReference).append("\n");

        bill.append("----------------------------------------\n");
        bill.append("         THANK YOU FOR ORDERING!\n");
        bill.append("========================================\n");

        billArea.setText(bill.toString());

        JButton printButton = new JButton("Print Bill");
        JButton downloadButton = new JButton("Download PDF");
        JButton closeButton = new JButton("Close");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(printButton);
        buttonPanel.add(downloadButton);
        buttonPanel.add(closeButton);

        printButton.addActionListener(e -> {
            try {
                billArea.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Unable to print bill: " + ex.getMessage()
                );
            }
        });

        downloadButton.addActionListener(e -> {
            saveBillAsPDF(billArea.getText());
        });

        closeButton.addActionListener(e -> dispose());

        add(new JScrollPane(billArea), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void saveBillAsPDF(String billText) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save Order Receipt");

        chooser.setSelectedFile(
            new File("SmartCanteen_Bill.pdf")
        );

        int choice = chooser.showSaveDialog(this);

        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream content =
                     new PDPageContentStream(document, page)) {

                content.beginText();

                content.setFont(
                    new PDType1Font(
                        Standard14Fonts.FontName.COURIER
                    ),
                    10
                );

                content.setLeading(15);
                content.newLineAtOffset(40, 750);

                String[] lines = billText.split("\\R");

                for (String line : lines) {

                    content.showText(line);
                    content.newLine();
                }

                content.endText();
            }

            document.save(file);

            JOptionPane.showMessageDialog(
                this,
                "Bill PDF saved successfully!\n"
                + file.getAbsolutePath()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "PDF creation failed: " + e.getMessage()
            );
        }
    }
}
