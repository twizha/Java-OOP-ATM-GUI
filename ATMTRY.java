package ATM_GUI;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ATMTRY extends JFrame {
    private JTextPane screen;
    private BankService bankService;
    private UserAccount currentUser;
    private StringBuilder inputBuffer;
    private MiddlePanel middlePanel;
	private String recipientAccountNumber;
    private static final SimpleAttributeSet CENTER;

    static {
        new JTextPane().getStyledDocument();
        CENTER = new SimpleAttributeSet();
        StyleConstants.setAlignment(CENTER, StyleConstants.ALIGN_CENTER);
    }

    public ATMTRY() {
        setSize(900, 700);
        setBounds(300, 50, 900, 700);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        inputBuffer = new StringBuilder();
        bankService = new BankServicing();

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new LineBorder(Color.decode("#A2A0A0"), 10));
        add(mainPanel);

        screen = new JTextPane();
        screen.setEditable(false);
        screen.setBorder(new LineBorder(Color.DARK_GRAY, 2));
        screen.setBackground(Color.decode("#1ACF77"));
        screen.setFont(new Font("Bookman Old Style", Font.BOLD, 20));
        
        StyledDocument doc = screen.getStyledDocument();
        doc.setParagraphAttributes(0, doc.getLength(), CENTER, false);

        mainPanel.add(new HeaderPanel(), BorderLayout.NORTH);
        middlePanel = new MiddlePanel(screen, inputBuffer, bankService, currentUser);
        mainPanel.add(middlePanel, BorderLayout.CENTER);
		mainPanel.add(new NumberPanel(screen, inputBuffer, bankService, currentUser, recipientAccountNumber), BorderLayout.SOUTH);

        addKeyListenerToFrame();
        displayEnterPinMessage();
    }

    private void addKeyListenerToFrame() {
        KeyAdapter keyAdapter = new KeyAdapter() {
            boolean exitConfirmation = false;

            @Override
            public void keyPressed(KeyEvent e) {
                char keyChar = e.getKeyChar();
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    middlePanel.handleBackspace();
                    middlePanel.handlePinBackspace();
                } else if (Character.isDigit(keyChar)) {
                    if (middlePanel.isExpectingPin()) {
                        handlePinInput(String.valueOf(keyChar));
                    } else {
                        middlePanel.handleAmountInput(keyChar);
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (exitConfirmation) {
                        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                            displayWelcomeMessage();
                            exitConfirmation = false;
                        } else if (keyChar == 'x') {
                            System.exit(0);
                        }
                    } else {
                        if (middlePanel.isExpectingPin()) {
                            verifyPinAndDisplayMessage();
                        } else {
                            middlePanel.processTransaction();
                        }
                    }
                } else if (Character.toLowerCase(keyChar) == 'x') {
                    if (!exitConfirmation) {
                        confirmLogout();
                        exitConfirmation = true;
                    } else {
                        System.exit(0);
                    }
                } else {
                    handleTransactionShortcut(keyChar);
                }
            }
        };
        this.addKeyListener(keyAdapter);
        this.setFocusable(true);
        this.requestFocusInWindow();
    }


    private void handleTransactionShortcut(char keyChar) {
        switch (keyChar) {
            case 'w':
            case 'W':
                middlePanel.handleTransaction(TransactionType.WITHDRAWAL);
                break;
            case 'b':
            case 'B':
                middlePanel.handleTransaction(TransactionType.BALANCE_INQUIRY);
                break;
            case 't':
            case 'T':
                middlePanel.handleTransaction(TransactionType.WIRE_TRANSFER);
                break;
            case 'd':
            case 'D':
                middlePanel.handleTransaction(TransactionType.DEPOSIT);
                break;
            case 'p':
            case 'P':
                middlePanel.handleTransaction(TransactionType.ONLINE_PAYMENT);
                break;
            case 'r':
            case 'R':
                middlePanel.handleTransaction(TransactionType.VIEW_ACCOUNT);
                break;
            default:
                break;
        }
    }
    private void handlePinInput(String pinDigit) {
        inputBuffer.append(pinDigit);
        String pin =  "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "Enter PIN: ";
        screen.setText(pin + inputBuffer.toString());
        if (inputBuffer.length() == 4) {
            verifyPinAndDisplayMessage();
        }
    }

    private void verifyPinAndDisplayMessage() {
        if (inputBuffer.length() == 4) {
            currentUser = bankService.getUserAccount(inputBuffer.toString());
            if (currentUser != null) {
                middlePanel.setCurrentUser(currentUser);
                middlePanel.setExpectingPin(false);
                displayWelcomeMessage();
                inputBuffer.setLength(0);
            } else {
            	String pin =  "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Invalid PIN. Please try again.";
                screen.setText(pin);
                inputBuffer.setLength(0);
            }
        }
    }

    private void displayEnterPinMessage() {
        StyledDocument doc = screen.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        String pin =  "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "Enter PIN: ";
        try {
            doc.setParagraphAttributes(0, doc.getLength(), center, false);
            doc.insertString(doc.getLength(), pin, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void displayWelcomeMessage() {
        String welcome =
                "Welcome, " + currentUser.getAccountName() + "!\n"
                        + "                                                                  \n"
                        + " Withdraw                                                            Deposit\n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + " Balance Inquiry                                      Online Payment\n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + " Transfer                                                     View Account\n";
        screen.setText(welcome);
    }

    private void confirmLogout() {
        String confirm = "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "Are you sure you want to exit?\n"
                + "Press [ X ] Exit to Log out\n"
                + "Press [ ↩ ] Enter to Cancel\n"
                + "                                                                  \n"
                + "                                                                  \n";
        screen.setText(confirm);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ATMTRY atm = new ATMTRY();
            atm.setVisible(true);
        });
    }
}
