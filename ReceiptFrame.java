package ATM_GUI;

import javax.swing.*;
import java.awt.*;

public class ReceiptFrame extends JFrame {

    private JTextArea textArea;

    public ReceiptFrame(String transactionDetails) {
        setTitle("Transaction Receipt");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setText(transactionDetails);

        JScrollPane scrollPane = new JScrollPane(textArea);

        add(scrollPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Example usage: open the receipt frame with some transaction details
            String transactionDetails = "Transaction Type: Withdrawal\nAmount: $100\nDate: 2024-05-19";
            ReceiptFrame receiptFrame = new ReceiptFrame(transactionDetails);
            receiptFrame.setVisible(true);
        });
    }
}

