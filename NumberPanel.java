package ATM_GUI;

import javax.swing.*;
import java.awt.*;

public class NumberPanel extends JPanel {
    private JTextPane screen;
    private StringBuilder inputBuffer;
    private BankService bankService;
    private UserAccount currentUser;
    private TransactionType currentTransaction;
    private String recipientAccountNumber;

    public NumberPanel(JTextPane screen, StringBuilder inputBuffer, BankService bankService, UserAccount currentUser, String recipientAccountNumber) {
        this.screen = screen;
        this.inputBuffer = inputBuffer;
        this.bankService = bankService;
        this.currentUser = currentUser;
        this.recipientAccountNumber = recipientAccountNumber;

        setLayout(new GridLayout(4, 4, 30, 20));
        setPreferredSize(new Dimension(250, 250));
        setBorder(CustomBorder.createCompoundBorder());
        setBackground(Color.DARK_GRAY);

        String[][] buttonLabels = {
                {"1", "2", "3", "Clear"},
                {"4", "5", "6", "Enter"},
                {"7", "8", "9", "Exit"},
                {"", "0", "", ""}
        };

        for (String[] row : buttonLabels) {
            for (String label : row) {
                if (!label.isEmpty()) {
                    JButton button = createRoundedButton(label);
                    if (label.equals("Enter")) {
                        button.setBackground(Color.decode("#07A959"));
                        button.addActionListener(e -> executeTransaction());
                    } else if (label.equals("Exit")) {
                        button.setBackground(Color.decode("#DC4437"));
                        button.addActionListener(e -> System.exit(0));
                    } else {
                        button.addActionListener(e -> appendToInputBuffer(button.getText()));
                        if (label.equals("Clear")) {
                            button.setBackground(Color.decode("#F5B400"));
                            button.addActionListener(e -> handleClear());
                        }
                    }
                    add(button);
                } else {
                    add(new JLabel());
                }
            }
        }
    }

    private JButton createRoundedButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(80, 40));
        button.setUI(new RoundedButtonUI());
        button.setBackground(Color.LIGHT_GRAY);
        button.setFont(new Font("Bookman Old Style", Font.BOLD, 20));
        button.setContentAreaFilled(false);
        return button;
    }

    private void handleClear() {
        if (inputBuffer.length() > 0) {
            inputBuffer.setLength(inputBuffer.length() - 1);
            screen.setText(inputBuffer.toString());
        }
    }

    private void appendToInputBuffer(String text) {
        inputBuffer.append(text);
        screen.setText(inputBuffer.toString());
    }

    private void executeTransaction() {
        if (currentTransaction == null) {
            return;
        }
        if (currentTransaction == TransactionType.ENTER_PIN) {
            verifyPin();
            return;
        }
        try {
            double amount = Double.parseDouble(inputBuffer.toString());
            switch (currentTransaction) {
                case WITHDRAWAL:
                    bankService.withdraw(currentUser, amount);
                    break;
                case DEPOSIT:
                    bankService.deposit(currentUser, amount);
                    break;
                case WIRE_TRANSFER:
                	bankService.wireTransfer(currentUser, amount, recipientAccountNumber );
                    screen.setText("Enter recipient account number:");
                    inputBuffer.setLength(0);
                    return;
                case ONLINE_PAYMENT:
                    screen.setText("Enter recipient:");
                    inputBuffer.setLength(0);
                    return;
                default:
                    break;
            }
            screen.setText("Transaction Successful. "
            		+ "\nNew Balance: " + currentUser.getBalance());
        } catch (NumberFormatException e) {
            screen.setText("Invalid amount. "
            		+ "\nPlease enter a valid number.");
        } catch (IllegalArgumentException e) {
            screen.setText(e.getMessage());
        }
        inputBuffer.setLength(0);
    }

    private void verifyPin() {
        currentUser = bankService.getUserAccount(inputBuffer.toString());
        if (currentUser != null) {
            inputBuffer.setLength(0);
        } else {
            screen.setText("Invalid PIN. Please try again.");
            inputBuffer.setLength(0);
        }
    }


    public void setCurrentTransaction(TransactionType currentTransaction) {
        this.currentTransaction = currentTransaction;
    }
}

