package ATM_GUI;

import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class MiddlePanel extends JPanel {
    private JTextPane screen;
    private StringBuilder inputBuffer;
    private UserAccount currentUser;
    private BankService bankService;
    private TransactionType currentTransaction;
    private boolean isExpectingPin;
    
    private JButton withdrawButton;
    private JButton balanceInquiryButton;
    private JButton wireTransferButton;
    private JButton depositButton;
    private JButton onlinePaymentButton;
    private JButton printReceiptButton;
    
    private static final SimpleAttributeSet CENTER;

    static {
        new JTextPane().getStyledDocument();
        CENTER = new SimpleAttributeSet();
        StyleConstants.setAlignment(CENTER, StyleConstants.ALIGN_CENTER);
    }

    public MiddlePanel(JTextPane screen, StringBuilder inputBuffer, BankService bankService, UserAccount currentUser) {
        this.screen = screen;
        this.inputBuffer = inputBuffer;
        this.bankService = bankService;
        this.currentUser = currentUser;
        this.isExpectingPin = true;

        setLayout(new BorderLayout());
        add(screen, BorderLayout.CENTER);
        add(new LeftButtonPanel(), BorderLayout.WEST);
        add(new RightButtonPanel(), BorderLayout.EAST);
        addKeyListenerToPanel();
        setFocusable(true);
        requestFocusInWindow();
        
        StyledDocument doc = screen.getStyledDocument();
        doc.setParagraphAttributes(0, doc.getLength(), CENTER, false);
    }

    private void addKeyListenerToPanel() {
        KeyAdapter keyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                char keyChar = e.getKeyChar();
                JButton buttons = getButtonForKey(e.getKeyChar());
                JButton buttonToDarken = null;
                if (Character.isDigit(keyChar)) {
                	buttons.setBackground(Color.DARK_GRAY);
                    if (isExpectingPin) {
                        handlePinInput(keyChar);
                    } else {
                        handleAmountInput(keyChar);
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                	setBackground(Color.decode("#127443"));
                    if (isExpectingPin) {
                        verifyPinAndDisplayMessage();
                    } else {
                        processTransaction();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                	setBackground(Color.decode("#DBA005"));
                    handleBackspace();
                    handlePinBackspace();
                    handleWireTransferKeyEvent(e);
                } else {
                	buttonToDarken = getButtonForKey(keyChar);
                    if (buttonToDarken != null) {
                        buttonToDarken.setBackground(Color.DARK_GRAY);
                    }
                    handleTransactionShortcut(keyChar);
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {
                char keyChar = e.getKeyChar();
                JButton buttonToLighten = getButtonForKey(keyChar);

                setBackground(Color.LIGHT_GRAY);
                if (buttonToLighten != null) {
                    buttonToLighten.setBackground(Color.LIGHT_GRAY);
                }
            }
        };
        this.addKeyListener(keyAdapter);
    }
    
    private JButton getButtonForKey(char keyChar) {
        switch (Character.toLowerCase(keyChar)) {
            case 'w':
                return withdrawButton;
            case 'b':
                return balanceInquiryButton;
            case 't':
                return wireTransferButton;
            case 'd':
                return depositButton;
            case 'p':
                return onlinePaymentButton;
            case 'r':
                return printReceiptButton;
            default:
                return null;
        }
    }

    private void handleTransactionShortcut(char keyChar) {
        switch (keyChar) {
            case 'w':
            case 'W':
                handleTransaction(TransactionType.WITHDRAWAL);
                break;
            case 'b':
            case 'B':
                handleTransaction(TransactionType.BALANCE_INQUIRY);
                break;
            case 't':
            case 'T':
                handleTransaction(TransactionType.WIRE_TRANSFER);
                break;
            case 'd':
            case 'D':
                handleTransaction(TransactionType.DEPOSIT);
                break;
            case 'p':
            case 'P':
                handleTransaction(TransactionType.ONLINE_PAYMENT);
                break;
            case 'r':
            case 'R':
                handleTransaction(TransactionType.VIEW_ACCOUNT);
                break;
            default:
                break;
        }
    }

    private String getDescription(TransactionType type) {
        switch (type) {
            case WITHDRAWAL:
                return "Withdrawal";
            case DEPOSIT:
                return "Deposit";
            case ONLINE_PAYMENT:
                return "Online Payment";
            case BALANCE_INQUIRY:
                return "Balance Inquiry";
            case WIRE_TRANSFER:
                return "Wire Transfer";
            case VIEW_ACCOUNT:
                return "View Account";
            default:
                return "";
        }
    }

    void handleAmountInput(char keyChar) {
        if (currentTransaction != null) {
            inputBuffer.append(keyChar);
            String enter =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Enter " + getDescription(currentTransaction) + " Amount: " + inputBuffer.toString();
            screen.setText(enter);
        }
    }

    void handleBackspace() {
        if (inputBuffer.length() > 0) {
            String enter =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Enter " + getDescription(currentTransaction) + " Amount: " + inputBuffer.deleteCharAt(inputBuffer.length() - 1);
            screen.setText(enter);
        }
    }

    void processTransaction() {
        if (currentTransaction != null) {
            switch (currentTransaction) {
                case WITHDRAWAL:
                    processWithdrawal();
                    break;
                case DEPOSIT:
                    processDeposit();
                    break;
                case ONLINE_PAYMENT:
                    processOnlinePayment();
                    break;
                case BALANCE_INQUIRY:
                    processBalanceInquiry();
                    break;
                case WIRE_TRANSFER:
                    processWireTransfer();
                    break;
                case VIEW_ACCOUNT:
                    viewAccount();
                    break;
                default:
                    break;
            }
        }
    }

    private void processWithdrawal() {
        if (currentUser == null) {
        	String pin =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Please enter your pin first.";
            screen.setText(pin);
            return;
        }
        try {
            double amount = Double.parseDouble(inputBuffer.toString());
            if (amount <= currentUser.getBalance()) {
                currentUser.setBalance(currentUser.getBalance() - amount);
                String success =  "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Withdrawal successful. "
                        + "\nNew balance: $ ";
                screen.setText(success + currentUser.getBalance());
            } else {
            	String fail =  "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Insufficient funds for withdrawal. "
                        + "\nYour balance is: $ ";
                screen.setText(fail + currentUser.getBalance());
            }
        } catch (NumberFormatException e) {
        	String invalid =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Invalid deposit amount. "
                    + "\nPlease enter a valid number.";
            screen.setText(invalid + inputBuffer.toString());
        } finally {
            inputBuffer.setLength(0);
        }
    }

    private void processDeposit() {
        if (currentUser == null) {
        	String pin =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Please enter your pin first.";
            screen.setText(pin);
            return;
        }
        try {
            double amount = Double.parseDouble(inputBuffer.toString());
            currentUser.setBalance(currentUser.getBalance() + amount);
            String success =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Deposit successful. "
                    + "\nNew balance: $ ";
            screen.setText(success + currentUser.getBalance());
        } catch (NumberFormatException e) {
        	String invalid =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Invalid deposit amount. "
                    + "\nPlease enter a valid number.";
            screen.setText(invalid + inputBuffer.toString());
        } finally {
            inputBuffer.setLength(0);
        }
    }

    private void processOnlinePayment() {
        if (currentUser == null) {
            String pin = "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Please enter your pin first.";
            screen.setText(pin);
            return;
        }
        try {
            double amount = Double.parseDouble(inputBuffer.toString());
            if (amount <= currentUser.getBalance()) {
                currentUser.setBalance(currentUser.getBalance() - amount);
                String success = "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Online payment of $ " + amount + " successful. "
                        		+ "\nNew balance: $ ";
                screen.setText(success + currentUser.getBalance());
            } else {
                String fail = "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Insufficient funds for online payment. "
                        + "\nYour balance is: $ ";
                screen.setText(fail + currentUser.getBalance());
            }
        } catch (NumberFormatException e) {
            String invalid = "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Invalid payment amount. "
                    + "\nPlease enter a valid number.";
            screen.setText(invalid);
        } finally {
            inputBuffer.setLength(0);
        }
    }

    private void processBalanceInquiry() {
        if (currentUser == null) {
        	String pin =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Please enter your pin first.";
            screen.setText(pin);
            return;
        }
        String balance =  "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "Current Balance: $ " + inputBuffer.toString();
        screen.setText(balance + currentUser.getBalance());
    }

    private void processWireTransfer() {
        if (currentUser == null) {
            String pinMessage = "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Please enter your pin first.";
            screen.setText(pinMessage);
            return;
        }

        if (currentTransaction == null) {
            currentTransaction = TransactionType.WIRE_TRANSFER;
            inputBuffer.setLength(0);
            String recipientPrompt = "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Enter recipient account number: ";
            screen.setText(recipientPrompt);
            return;
        } 

        if (currentTransaction == TransactionType.WIRE_TRANSFER) {
            if (inputBuffer.length() == 0) {
                String recipientPrompt = "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Enter recipient account number: ";
                screen.setText(recipientPrompt);
            } else {
                String recipientAccountNumber = inputBuffer.toString().trim();

                if (!recipientAccountNumber.isEmpty()) {
                    currentTransaction = TransactionType.WIRE_TRANSFER_AMOUNT;
                    inputBuffer.setLength(0);
                    String amountPrompt = "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "Enter transfer amount: ";
                    screen.setText(amountPrompt);
                } else {
                    String emptyMessage = "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "Recipient account number cannot be empty.";
                    screen.setText(emptyMessage);
                    inputBuffer.setLength(0);
                }
            }
            return;
        } 

        if (currentTransaction == TransactionType.WIRE_TRANSFER_AMOUNT) {
            if (inputBuffer.length() == 0) {
                String amountPrompt = "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Enter transfer amount: ";
                screen.setText(amountPrompt);
            } else {
                try {
                    double transferAmount = Double.parseDouble(inputBuffer.toString().trim());

                    if (transferAmount > 0 && transferAmount <= currentUser.getBalance()) {
                        currentUser.setBalance(currentUser.getBalance() - transferAmount);
                        String successMessage = "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "Wire transfer successful. "
                                + "\nNew balance: $ " + currentUser.getBalance();
                        screen.setText(successMessage);

                        currentTransaction = null;
                        inputBuffer.setLength(0);
                    } else {
                        String failMessage = "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "Insufficient funds for wire transfer. "
                                + "\nYour balance is: $ " + currentUser.getBalance();
                        screen.setText(failMessage);

                        currentTransaction = TransactionType.WIRE_TRANSFER;
                        inputBuffer.setLength(0);
                        String recipientPrompt = "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "                                                                  \n"
                                + "Enter recipient account number: ";

                        Timer timer = new Timer(3000, e -> screen.setText(recipientPrompt));
                        timer.setRepeats(false);
                        timer.start();
                    }
                } catch (NumberFormatException e) {
                    String invalidMessage = "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "                                                                  \n"
                            + "Invalid transfer amount. "
                            + "\nPlease enter a valid number.";
                    screen.setText(invalidMessage);
                    inputBuffer.setLength(0);
                }
            }
            return;
        }
    }

    private void handleWireTransferKeyEvent(KeyEvent e) {
        char keyChar = e.getKeyChar();
        int keyCode = e.getKeyCode();
        
        if (Character.isDigit(keyChar) || keyChar == '.') {
            inputBuffer.append(keyChar);
        } else if (keyCode == KeyEvent.VK_ENTER) {
            processWireTransfer();
        } else if (keyCode == KeyEvent.VK_BACK_SPACE) {
            handleWireTransferBackspace();
        }
    }

    private void handleWireTransferBackspace() {
        if (inputBuffer.length() > 0) {
            inputBuffer.deleteCharAt(inputBuffer.length() - 1);
        } else if (currentTransaction == TransactionType.WIRE_TRANSFER_AMOUNT) {
            currentTransaction = TransactionType.WIRE_TRANSFER;
            String recipientPrompt = "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Enter recipient account number: ";
            screen.setText(recipientPrompt);
        }
    }

    
    private void viewAccount() {
        if (currentUser == null) {
        	String acc =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Name: " + currentUser.getAccountName() 
                    + "\nAccount Number: " + currentUser.getAccountNumber() 
                    + "\nCurrent Balance: " + currentUser.getBalance();
            screen.setText(acc);
            return;
        }
    }


    public void handleTransaction(TransactionType type) {
        if (currentUser == null) {
        	String pin =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Please enter your pin first.";
            screen.setText(pin);
            return;
        }
        currentTransaction = type;
        inputBuffer.setLength(0);
        isExpectingPin = false;
        switch (type) {
            case WITHDRAWAL:
            	 String withdraw =  "                                                                  \n"
                         + "                                                                  \n"
                         + "                                                                  \n"
                         + "                                                                  \n"
                         + "                                                                  \n"
                         + "                                                                  \n"
                         + "Your Balance is: $" + currentUser.getBalance() + "\nEnter Withdrawal Amount:";
                screen.setText(withdraw);
                break;
            case BALANCE_INQUIRY:
                processBalanceInquiry();
                break;
            case WIRE_TRANSFER:
                processWireTransfer();
                break;
            case DEPOSIT:
            	String deposit =  "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Enter Deposit Amount:";
                screen.setText(deposit);
                break;
            case ONLINE_PAYMENT:
            	String payment =  "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "                                                                  \n"
                        + "Your Balance is: $" + currentUser.getBalance() + "\nEnter Payment Amount:";
                screen.setText(payment);
                break;
            case VIEW_ACCOUNT:
            	viewAccount();
                break;
            default:
                break;
        }
    }
    
    private void verifyPinAndDisplayMessage() {
        if (inputBuffer.length() == 4) {
            currentUser = bankService.getUserAccount(inputBuffer.toString());
            if (currentUser != null) {
                setCurrentUser(currentUser);
                setExpectingPin(false); 
                screen.setText("Welcome, " + currentUser.getAccountName() + "!");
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
    
    private void handlePinInput(char keyChar) {
        inputBuffer.append(keyChar);
        String pin =  "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "                                                                  \n"
                + "Enter PIN:";
        screen.setText(pin + inputBuffer.toString());
        if (inputBuffer.length() == 4) {
            verifyPinAndDisplayMessage();
        }
    }
    
    void handlePinBackspace() {
        if (inputBuffer.length() > 0) {
            inputBuffer.deleteCharAt(inputBuffer.length() - 1);
            String pin =  "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "                                                                  \n"
                    + "Enter PIN:";
            screen.setText(pin + inputBuffer.toString());
        }
    }
    
    public void setCurrentUser(UserAccount currentUser) {
        this.currentUser = currentUser;
    }
    
    public boolean isExpectingPin() {
        return isExpectingPin;
    }

    public void setExpectingPin(boolean isExpectingPin) {
        this.isExpectingPin = isExpectingPin;
    }
    
    class LeftButtonPanel extends JPanel {
        public LeftButtonPanel() {
            setLayout(new GridLayout(3, 1, 20, 20));
            setBorder(CustomBorder.createCompoundBorder());
            setBackground(Color.decode("#656565"));

            JButton withdrawButton = createRoundedButton("W");
            withdrawButton.setFont(new Font("Bookman Old Style", Font.BOLD, 24));
            withdrawButton.addActionListener(e -> handleTransaction(TransactionType.WITHDRAWAL));
            add(withdrawButton);

            JButton balanceInquiryButton = createRoundedButton("B");
            balanceInquiryButton.setFont(new Font("Bookman Old Style", Font.BOLD, 24));
            balanceInquiryButton.addActionListener(e -> handleTransaction(TransactionType.BALANCE_INQUIRY));
            add(balanceInquiryButton);

            JButton wireTransferButton = createRoundedButton("T");
            wireTransferButton.setFont(new Font("Bookman Old Style", Font.BOLD, 24));
            wireTransferButton.addActionListener(e -> handleTransaction(TransactionType.WIRE_TRANSFER));
            add(wireTransferButton);
        }
    }
    class RightButtonPanel extends JPanel {
        public RightButtonPanel() {
            setLayout(new GridLayout(3, 1, 20, 20));
            setBorder(CustomBorder.createCompoundBorder());
            setBackground(Color.decode("#656565"));

            JButton depositButton = createRoundedButton("D");
            depositButton.setFont(new Font("Bookman Old Style", Font.BOLD, 24));
            depositButton.addActionListener(e -> handleTransaction(TransactionType.DEPOSIT));
            add(depositButton);

            JButton onlinePaymentButton = createRoundedButton("P");
            onlinePaymentButton.setFont(new Font("Bookman Old Style", Font.BOLD, 24));
            onlinePaymentButton.addActionListener(e -> handleTransaction(TransactionType.ONLINE_PAYMENT));
            add(onlinePaymentButton);

            JButton viewAccountButton = createRoundedButton("V");
            viewAccountButton.setFont(new Font("Bookman Old Style", Font.BOLD, 24));
            viewAccountButton.addActionListener(e -> handleTransaction(TransactionType.VIEW_ACCOUNT));
            add(viewAccountButton);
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
}